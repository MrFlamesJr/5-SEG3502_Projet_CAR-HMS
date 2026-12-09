package seg3502.carhms.application.dtos.queries

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

// ce que browse hikes affiche pour chaque randonnée (L1, cas 11, étape 3)
data class HikeDto(
    val hikeId: String,
    val title: String,
    val description: String,
    val trailName: String?,
    val difficulty: String,
    val startDateTime: LocalDateTime,
    val expectedDuration: Duration,
    val registrationDeadline: LocalDate,
    val organizerName: String?,
    val remainingPlaces: Int
)
