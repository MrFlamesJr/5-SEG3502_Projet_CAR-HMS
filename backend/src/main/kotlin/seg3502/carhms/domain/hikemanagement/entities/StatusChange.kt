package seg3502.carhms.domain.hikemanagement.entities

data class StatusChange(
    val status: HikeStatus,
    val performedBy: String?
)
