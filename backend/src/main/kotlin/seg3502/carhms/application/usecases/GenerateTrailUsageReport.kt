package seg3502.carhms.application.usecases

import seg3502.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3502.carhms.application.dtos.queries.TrailUsageReportDto

interface GenerateTrailUsageReport {
    fun generateTrailUsageReport(reportInfo: GenerateTrailUsageReportDto): TrailUsageReportDto
}
