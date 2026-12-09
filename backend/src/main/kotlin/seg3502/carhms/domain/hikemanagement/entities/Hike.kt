package seg3502.carhms.domain.hikemanagement.entities

import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

// chaque méthode change hikeStatus et ajoute un StatusChange. performedBy null = le système (close, markAsFull, reopen)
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
    var hikeStatus: HikeStatus
) {
    val statusChanges: MutableList<StatusChange> = ArrayList()

    // sign up : la dernière place est prise
    fun markAsFull() {
        hikeStatus = HikeStatus.FULL
        statusChanges.add(StatusChange(HikeStatus.FULL, null))
    }

    // cancel sign up : une place se libère et personne n'est en attente
    fun reopen() {
        hikeStatus = HikeStatus.OPEN
        statusChanges.add(StatusChange(HikeStatus.OPEN, null))
    }

    fun close() {
        hikeStatus = HikeStatus.CLOSED
        statusChanges.add(StatusChange(HikeStatus.CLOSED, null))
    }

    fun cancel(reason: String, performedBy: String) {
        cancellationReason = reason
        hikeStatus = HikeStatus.CANCELLED
        statusChanges.add(StatusChange(HikeStatus.CANCELLED, performedBy))
    }
}
