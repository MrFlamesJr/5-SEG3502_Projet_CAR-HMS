package seg3502.carhms.domain.hikers.entities

import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.LocalDate

class Hiker(
    val id: String,
    val userId: String,
    val email: String,
    var name: String,
    var phoneNumber: String,
    var homeAddress: String,
    var birthDate: LocalDate,
    val liabilityWaiverAccepted: Boolean,
    val guardianName: String?,
    var organizerLevel: Difficulty?,
    var emergencyContact: EmergencyContact,
    var organizerCertification: OrganizerCertification?,
    var skillLevel: SkillLevel,
    var membershipStatus: MembershipStatus
) {
    fun updateInformation(hikerInfo: UpdateHikerInformationDto) {
        val parsedSkillLevel = SkillLevel.values().firstOrNull {
            it.name.equals(hikerInfo.skillLevel, ignoreCase = true)
        } ?: throw IllegalArgumentException("Skill level is invalid.")
        name = hikerInfo.name
        phoneNumber = hikerInfo.phoneNumber
        homeAddress = hikerInfo.homeAddress
        birthDate = hikerInfo.birthDate
        emergencyContact = EmergencyContact(
            hikerInfo.emergencyContactName,
            hikerInfo.emergencyContactPhoneNumber
        )
        skillLevel = parsedSkillLevel
    }

    fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto) {
        membershipStatus = MembershipStatus.values().firstOrNull {
            it.name.equals(membershipInfo.membershipStatus, ignoreCase = true)
        } ?: throw IllegalArgumentException("Membership status is invalid.")
    }

    fun recordCertification(certificationInfo: RecordOrganizerCertificationDto) {
        val parsedLevel = Difficulty.values().firstOrNull {
            it.name.equals(certificationInfo.organizerLevel, ignoreCase = true)
        } ?: throw IllegalArgumentException("Organizer level is invalid.")
        organizerCertification = OrganizerCertification(
            certificationInfo.certificateNumber,
            certificationInfo.issueDate,
            certificationInfo.expirationDate
        )
        organizerLevel = parsedLevel
    }
}
