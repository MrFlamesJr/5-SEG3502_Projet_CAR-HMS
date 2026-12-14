package seg3502.carhms.domain.trails.facade

import seg3502.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3502.carhms.application.dtos.queries.TrailUsageReportDto

// le rapport d'utilisation d'un sentier compte les randonnées et les participants sur une période
interface TrailFacade {
    fun generateTrailUsageReport(reportInfo: GenerateTrailUsageReportDto): TrailUsageReportDto
}
