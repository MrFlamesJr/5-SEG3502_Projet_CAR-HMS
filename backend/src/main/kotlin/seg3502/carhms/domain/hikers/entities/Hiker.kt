package seg3502.carhms.domain.hikers.entities

import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.LocalDate

// TODO point 6 : coder les méthodes, les renommer ou en ajouter selon les diagrammes de séquence
// le DTO en paramètre comme Auction.createBid(bidInfo) dans l'exemple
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
        TODO("point 6")
    }

    fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto) {
        TODO("point 6")
    }

    fun recordCertification(certificationInfo: RecordOrganizerCertificationDto) {
        TODO("point 6")
    }
}
