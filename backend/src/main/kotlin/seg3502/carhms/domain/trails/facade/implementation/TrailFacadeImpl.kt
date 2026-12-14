package seg3502.carhms.domain.trails.facade.implementation

import seg3502.carhms.application.dtos.queries.GenerateTrailUsageReportDto
import seg3502.carhms.application.dtos.queries.TrailUsageReportDto
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import seg3502.carhms.domain.trails.facade.TrailFacade
import seg3502.carhms.domain.trails.repositories.TrailRepository

class TrailFacadeImpl(
    private val trailRepository: TrailRepository,
    private val hikeRepository: HikeRepository,
    private val signUpRepository: SignUpRepository
) : TrailFacade {
    override fun generateTrailUsageReport(reportInfo: GenerateTrailUsageReportDto): TrailUsageReportDto {
        val trail = trailRepository.findByName(reportInfo.trailName)
            ?: throw IllegalArgumentException("Trail is not an NCC trail.")
        val hikes = hikeRepository.findAll().filter {
            val hikeDate = it.startDateTime.toLocalDate()
            it.trailId == trail.id && hikeDate >= reportInfo.startDate && hikeDate <= reportInfo.endDate
        }
        val participantCount = hikes.sumOf { hike ->
            signUpRepository.findByHike(hike.id).count { it.signUpStatus == SignUpStatus.CONFIRMED }
        }
        return TrailUsageReportDto(
            trailName = trail.name,
            startDate = reportInfo.startDate,
            endDate = reportInfo.endDate,
            hikeCount = hikes.size,
            participantCount = participantCount,
            cancelledHikeCount = hikes.count { it.hikeStatus == HikeStatus.CANCELLED }
        )
    }
}
