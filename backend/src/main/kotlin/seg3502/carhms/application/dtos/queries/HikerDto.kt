package seg3502.carhms.application.dtos.queries

import java.time.LocalDate

data class HikerDto(
    val hikerId: String,
    val email: String,
    val name: String,
    val phoneNumber: String,
    val homeAddress: String,
    val birthDate: LocalDate,
    val emergencyContactName: String,
    val emergencyContactPhoneNumber: String,
    val skillLevel: String,
    val membershipStatus: String,
    val organizerLevel: String?,
    val certificateNumber: String?,
    val certificationIssueDate: LocalDate?,
    val certificationExpirationDate: LocalDate?
)
