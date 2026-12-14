package seg3502.carhms.application.dtos.queries

import java.time.LocalDate

data class TrailUsageReportDto(
    val trailName: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val hikeCount: Int,
    val participantCount: Int,
    val cancelledHikeCount: Int
)
