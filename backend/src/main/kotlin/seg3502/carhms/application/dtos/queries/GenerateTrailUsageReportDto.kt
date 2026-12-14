package seg3502.carhms.application.dtos.queries

import java.time.LocalDate

data class GenerateTrailUsageReportDto(
    val trailName: String,
    val startDate: LocalDate,
    val endDate: LocalDate
)
