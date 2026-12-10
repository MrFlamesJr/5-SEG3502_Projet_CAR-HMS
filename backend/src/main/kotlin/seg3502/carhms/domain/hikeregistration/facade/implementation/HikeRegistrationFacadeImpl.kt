package seg3502.carhms.domain.hikeregistration.facade.implementation

import seg3502.carhms.application.dtos.queries.CancelSignUpDto
import seg3502.carhms.application.dtos.queries.SignUpForHikeDto
import seg3502.carhms.application.services.CurrentUserProvider
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.events.HikeFilled
import seg3502.carhms.domain.hikemanagement.events.HikeReopened
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.events.SignUpCancelled
import seg3502.carhms.domain.hikeregistration.events.SignUpConfirmed
import seg3502.carhms.domain.hikeregistration.events.SignUpCreated
import seg3502.carhms.domain.hikeregistration.factories.SignUpFactory
import seg3502.carhms.domain.hikeregistration.facade.HikeRegistrationFacade
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Date
import java.util.UUID

// TODO point 6 : implémenter les opérations de la façade
// repositories, factories et eventEmitter en private var dans le constructeur, comme AuctionFacadeImpl dans l'exemple
// les règles et vérifications des features se font ici (pas de service du domaine)
class HikeRegistrationFacadeImpl(
    private val hikerRepository: HikerRepository,
    private val hikeRepository: HikeRepository,
    private val signUpRepository: SignUpRepository,
    private val signUpFactory: SignUpFactory,
    private val notificationFacade: NotificationFacade,
    private val currentUserProvider: CurrentUserProvider,
    private val eventEmitter: DomainEventEmitter
) : HikeRegistrationFacade {
    override fun signUpForHike(signUpInfo: SignUpForHikeDto) {
        val hiker = hikerRepository.find(signUpInfo.hikerId)
            ?: throw IllegalArgumentException("Hiker does not exist.")
        val hike = hikeRepository.find(signUpInfo.hikeId)
            ?: throw IllegalArgumentException("Hike does not exist.")
        requireCurrentUser(hiker.userId, hiker.id)
        require(hiker.membershipStatus == MembershipStatus.ACTIVE) { "Membership must be active." }
        require(hike.hikeStatus == HikeStatus.OPEN || hike.hikeStatus == HikeStatus.FULL) {
            "Registration is not open."
        }
        require(!LocalDate.now().isAfter(hike.registrationDeadline)) { "Registration deadline has passed." }
        require(hike.startDateTime.isAfter(LocalDateTime.now())) { "Hike has already started." }
        require(isSkillLevelEligible(hiker.skillLevel.ordinal, hike.difficulty.ordinal)) {
            "Hike is above the hiker's skill level."
        }
        val existing = signUpRepository.findByHike(hike.id).any {
            it.hikerId == hiker.id && it.signUpStatus != SignUpStatus.CANCELLED
        }
        require(!existing) { "Hiker already has an active signup." }

        val confirmedCount = signUpRepository.findByHike(hike.id)
            .count { it.signUpStatus == SignUpStatus.CONFIRMED }
        val status = if (hike.hikeStatus == HikeStatus.OPEN && confirmedCount < hike.capacity) {
            SignUpStatus.CONFIRMED
        } else {
            SignUpStatus.WAITLISTED
        }
        val signUp = signUpFactory.createSignUp(signUpInfo, status)
        signUpRepository.save(signUp)
        eventEmitter.emit(
            SignUpCreated(UUID.randomUUID(), Date(), signUp.id, signUp.hikerId, signUp.hikeId)
        )
        if (status == SignUpStatus.CONFIRMED) {
            notificationFacade.sendSignUpConfirmationEmail(hiker, hike)
            if (confirmedCount + 1 == hike.capacity) {
                hike.markAsFull()
                hikeRepository.save(hike)
                eventEmitter.emit(HikeFilled(UUID.randomUUID(), Date(), hike.id))
            }
        } else {
            notificationFacade.sendWaitlistConfirmationEmail(hiker, hike)
        }
    }

    override fun cancelSignUp(cancelInfo: CancelSignUpDto) {
        val hike = hikeRepository.find(cancelInfo.hikeId)
            ?: throw IllegalArgumentException("Hike does not exist.")
        val hiker = hikerRepository.find(cancelInfo.hikerId)
            ?: throw IllegalArgumentException("Hiker does not exist.")
        requireCurrentUser(hiker.userId, hiker.id)
        require(!LocalDate.now().isAfter(hike.registrationDeadline)) { "Registration deadline has passed." }
        val activeSignUps = signUpRepository.findByHike(hike.id)
        val signUp = activeSignUps.firstOrNull {
            it.hikerId == cancelInfo.hikerId && it.signUpStatus != SignUpStatus.CANCELLED
        } ?: throw IllegalArgumentException("Active signup does not exist.")
        val wasConfirmed = signUp.signUpStatus == SignUpStatus.CONFIRMED
        signUp.cancel()
        signUpRepository.save(signUp)
        eventEmitter.emit(SignUpCancelled(UUID.randomUUID(), Date(), signUp.id))

        if (wasConfirmed) {
            val nextOnWaitlist = activeSignUps
                .filter { it.signUpStatus == SignUpStatus.WAITLISTED }
                .minByOrNull { it.signedUpAt }
            if (nextOnWaitlist != null) {
                nextOnWaitlist.confirm()
                signUpRepository.save(nextOnWaitlist)
                eventEmitter.emit(SignUpConfirmed(UUID.randomUUID(), Date(), nextOnWaitlist.id))
                val promotedHiker = hikerRepository.find(nextOnWaitlist.hikerId)
                    ?: throw IllegalStateException("Waitlisted hiker does not exist.")
                notificationFacade.sendSignUpConfirmationEmail(promotedHiker, hike)
            } else if (hike.hikeStatus == HikeStatus.FULL) {
                hike.reopen()
                hikeRepository.save(hike)
                eventEmitter.emit(HikeReopened(UUID.randomUUID(), Date(), hike.id))
            }
        }
    }

    private fun requireCurrentUser(userId: String, hikerId: String) {
        val currentUserId = currentUserProvider.currentUserId()
            ?: throw IllegalArgumentException("Authentication is required.")
        require(currentUserId == userId || currentUserId == hikerId) {
            "A hiker can only manage their own signup."
        }
    }

    private fun isSkillLevelEligible(skillLevel: Int, hikeDifficulty: Int): Boolean =
        hikeDifficulty <= skillLevel + 1
}
