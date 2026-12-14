package seg3502.carhms.domain.hikers.facade.implementation

import seg3502.carhms.application.dtos.queries.HikerDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.application.services.CurrentUserProvider
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.events.HikerCreated
import seg3502.carhms.domain.hikers.events.HikerUpdated
import seg3502.carhms.domain.hikers.events.InvitationCodeUsed
import seg3502.carhms.domain.hikers.events.MembershipStatusUpdated
import seg3502.carhms.domain.hikers.events.OrganizerCertificationRecorded
import seg3502.carhms.domain.hikers.factories.HikerFactory
import seg3502.carhms.domain.hikers.facade.HikerFacade
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.hikers.repositories.InvitationCodeRepository
import seg3502.carhms.domain.identity.facade.IdentityFacade
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.LocalDate
import java.time.Period
import java.util.Date
import java.util.UUID

// les règles et vérifications des features se font ici (pas de service du domaine)
class HikerFacadeImpl(
    private val hikerRepository: HikerRepository,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val hikerFactory: HikerFactory,
    private val identityFacade: IdentityFacade,
    private val currentUserProvider: CurrentUserProvider,
    private val eventEmitter: DomainEventEmitter
) : HikerFacade {
    override fun registerHiker(hikerInfo: RegisterHikerDto): String {
        require(hikerInfo.email.isNotBlank()) { "Email is required." }
        require(hikerInfo.password.isNotBlank()) { "Password is required." }
        require(hikerInfo.name.isNotBlank()) { "Name is required." }
        require(hikerInfo.phoneNumber.isNotBlank()) { "Phone number is required." }
        require(hikerInfo.homeAddress.isNotBlank()) { "Home address is required." }
        require(hikerInfo.emergencyContactName.isNotBlank()) { "Emergency contact name is required." }
        require(hikerInfo.emergencyContactPhoneNumber.isNotBlank()) {
            "Emergency contact phone number is required."
        }
        require(hikerInfo.birthDate.isBefore(LocalDate.now())) { "Birth date must be in the past." }
        require(SkillLevel.values().any { it.name.equals(hikerInfo.skillLevel, ignoreCase = true) }) {
            "Skill level is invalid."
        }
        require(hikerInfo.liabilityWaiverAccepted) { "Liability waiver must be accepted." }
        val age = Period.between(hikerInfo.birthDate, LocalDate.now()).years
        require(age >= 18 || !hikerInfo.guardianName.isNullOrBlank()) {
            "A guardian is required for a minor."
        }
        require(hikerRepository.findByEmail(hikerInfo.email) == null) { "Email is already registered." }
        val invitationCode = invitationCodeRepository.find(hikerInfo.invitationCode)
            ?: throw IllegalArgumentException("Invitation code is invalid.")
        require(!invitationCode.used) { "Invitation code has already been used." }

        val account = identityFacade.createUserAccount(hikerInfo)
        val hiker = hikerFactory.createHiker(hikerInfo, account.id)
        hikerRepository.save(hiker)
        invitationCode.markAsUsed()
        invitationCodeRepository.save(invitationCode)
        eventEmitter.emit(HikerCreated(UUID.randomUUID(), Date(), hiker.id))
        eventEmitter.emit(InvitationCodeUsed(UUID.randomUUID(), Date(), invitationCode.code, hiker.id))
        return hiker.id
    }

    override fun updateHikerInformation(hikerInfo: UpdateHikerInformationDto) {
        val hiker = requireHiker(hikerInfo.hikerId)
        requireOwnHiker(hiker)
        validateProfile(hikerInfo)
        hiker.updateInformation(hikerInfo)
        hikerRepository.save(hiker)
        eventEmitter.emit(HikerUpdated(UUID.randomUUID(), Date(), hiker.id))
    }

    override fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto) {
        val hiker = requireHiker(membershipInfo.hikerId)
        requireAdministrator()
        require(MembershipStatus.values().any {
            it.name.equals(membershipInfo.membershipStatus, ignoreCase = true)
        }) { "Membership status is invalid." }
        hiker.updateMembershipStatus(membershipInfo)
        hikerRepository.save(hiker)
        eventEmitter.emit(MembershipStatusUpdated(UUID.randomUUID(), Date(), hiker.id))
    }

    override fun recordOrganizerCertification(certificationInfo: RecordOrganizerCertificationDto) {
        val hiker = requireHiker(certificationInfo.hikerId)
        requireAdministrator()
        require(certificationInfo.certificateNumber.isNotBlank()) { "Certificate number is required." }
        require(certificationInfo.issueDate <= LocalDate.now()) { "Issue date cannot be in the future." }
        require(certificationInfo.expirationDate > certificationInfo.issueDate) {
            "Expiration date must follow issue date."
        }
        require(certificationInfo.expirationDate >= LocalDate.now()) {
            "Certification must not be expired."
        }
        require(Difficulty.values().any {
            it.name.equals(certificationInfo.organizerLevel, ignoreCase = true)
        }) { "Organizer level is invalid." }
        hiker.recordCertification(certificationInfo)
        hikerRepository.save(hiker)
        eventEmitter.emit(OrganizerCertificationRecorded(UUID.randomUUID(), Date(), hiker.id))
    }

    override fun getHiker(hikerId: String): HikerDto = toHikerDto(requireHiker(hikerId))

    override fun getHikers(): List<HikerDto> = hikerRepository.findAll().map { toHikerDto(it) }

    private fun toHikerDto(hiker: Hiker): HikerDto = HikerDto(
        hikerId = hiker.id,
        email = hiker.email,
        name = hiker.name,
        phoneNumber = hiker.phoneNumber,
        homeAddress = hiker.homeAddress,
        birthDate = hiker.birthDate,
        emergencyContactName = hiker.emergencyContact.name,
        emergencyContactPhoneNumber = hiker.emergencyContact.phoneNumber,
        skillLevel = hiker.skillLevel.name,
        membershipStatus = hiker.membershipStatus.name,
        organizerLevel = hiker.organizerLevel?.name,
        certificateNumber = hiker.organizerCertification?.certificateNumber,
        certificationIssueDate = hiker.organizerCertification?.issueDate,
        certificationExpirationDate = hiker.organizerCertification?.expirationDate
    )

    private fun requireHiker(hikerId: String): Hiker =
        hikerRepository.find(hikerId) ?: throw IllegalArgumentException("Hiker does not exist.")

    private fun requireOwnHiker(hiker: Hiker) {
        val userId = currentUserProvider.currentUserId()
            ?: throw IllegalArgumentException("Authentication is required.")
        require(userId == hiker.userId || userId == hiker.id) { "A hiker can only update their own profile." }
    }

    private fun requireAdministrator() {
        val userId = currentUserProvider.currentUserId()
            ?: throw IllegalArgumentException("Authentication is required.")
        require(identityFacade.isAdministrator(userId)) { "Administrator role is required." }
    }

    private fun validateProfile(info: UpdateHikerInformationDto) {
        require(info.name.isNotBlank()) { "Name is required." }
        require(info.phoneNumber.isNotBlank()) { "Phone number is required." }
        require(info.homeAddress.isNotBlank()) { "Home address is required." }
        require(info.birthDate.isBefore(LocalDate.now())) { "Birth date must be in the past." }
        require(info.emergencyContactName.isNotBlank()) { "Emergency contact name is required." }
        require(info.emergencyContactPhoneNumber.isNotBlank()) {
            "Emergency contact phone number is required."
        }
        require(SkillLevel.values().any { it.name.equals(info.skillLevel, ignoreCase = true) }) {
            "Skill level is invalid."
        }
    }
}
