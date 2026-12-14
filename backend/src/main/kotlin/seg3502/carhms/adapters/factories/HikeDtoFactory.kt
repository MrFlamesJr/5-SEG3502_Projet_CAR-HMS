package seg3502.carhms.adapters.factories

import org.springframework.stereotype.Component
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.entities.StatusChange
import seg3502.carhms.domain.hikemanagement.factories.HikeFactory
import seg3502.carhms.domain.trails.entities.Difficulty
import java.util.UUID

@Component
class HikeDtoFactory : HikeFactory {
    override fun createHike(hikeInfo: CreateHikeDto, trailId: String, difficulty: Difficulty, performedBy: String): Hike {
        val hike = Hike(
            id = UUID.randomUUID().toString(),
            title = hikeInfo.title,
            description = hikeInfo.description,
            trailId = trailId,
            organizerId = hikeInfo.organizerId,
            startDateTime = hikeInfo.startDateTime,
            expectedDuration = hikeInfo.expectedDuration,
            registrationDeadline = hikeInfo.registrationDeadline,
            capacity = hikeInfo.capacity,
            difficulty = difficulty,
            cancellationReason = null,
            hikeStatus = HikeStatus.OPEN
        )
        hike.statusChanges.add(StatusChange(HikeStatus.OPEN, performedBy))
        return hike
    }
}
