package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3502.carhms.application.dtos.queries.TrailUsageReportDto
import seg3502.carhms.application.usecases.GenerateTrailUsageReport
import seg3502.carhms.domain.trails.facade.TrailFacade

class GenerateTrailUsageReportImpl(
    private val trailFacade: TrailFacade
) : GenerateTrailUsageReport {
    override fun generateTrailUsageReport(reportInfo: GenerateTrailUsageReportDto): TrailUsageReportDto =
        trailFacade.generateTrailUsageReport(reportInfo)
}
