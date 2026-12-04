package seg3502.carhms.domain.hikemanagement

data class StatusChange(
    val status: HikeStatus,
    val performedBy: String?
)
