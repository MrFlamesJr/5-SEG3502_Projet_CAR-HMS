package seg3502.carhms.domain.hikemanagement

import seg3502.carhms.domain.trails.Difficulty
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class Hike(
    val id: String,
    val title: String,
    val description: String,
    val trailId: String,
    val organizerId: String,
    val startDateTime: LocalDateTime,
    val expectedDuration: Duration,
    val registrationDeadline: LocalDate,
    val capacity: Int,
    val difficulty: Difficulty,
    var cancellationReason: String?,
    var hikeStatus: HikeStatus,
    val statusChanges: MutableList<StatusChange>
)
