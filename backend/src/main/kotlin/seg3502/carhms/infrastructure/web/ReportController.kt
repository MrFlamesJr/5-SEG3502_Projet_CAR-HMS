package seg3502.carhms.infrastructure.web

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import seg3502.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3502.carhms.application.dtos.queries.TrailUsageReportDto
import seg3502.carhms.application.usecases.GenerateTrailUsageReport
import java.time.LocalDate

@RestController
@RequestMapping("/api/reports")
class ReportController(
    private val generateTrailUsageReport: GenerateTrailUsageReport
) {
    @GetMapping("/trail-usage")
    fun trailUsage(
        @RequestParam trailName: String,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate
    ): TrailUsageReportDto =
        generateTrailUsageReport.generateTrailUsageReport(GenerateTrailUsageReportDto(trailName, startDate, endDate))
}
