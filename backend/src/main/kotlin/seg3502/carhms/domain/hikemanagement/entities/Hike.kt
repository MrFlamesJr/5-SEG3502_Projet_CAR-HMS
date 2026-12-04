package seg3502.carhms.domain.hikemanagement.entities

import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

// TODO point 6 : coder les méthodes, les renommer ou en ajouter selon les diagrammes de séquence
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
        TODO("point 6")
    }

    // cancel sign up : une place se libère et personne n'est en attente
    fun reopen() {
        TODO("point 6")
    }

    fun close() {
        TODO("point 6")
    }

    fun cancel(reason: String, performedBy: String) {
        TODO("point 6")
    }
}
