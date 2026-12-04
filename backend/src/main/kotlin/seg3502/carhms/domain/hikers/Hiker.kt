package seg3502.carhms.domain.hikers

import seg3502.carhms.domain.trails.Difficulty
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
)
