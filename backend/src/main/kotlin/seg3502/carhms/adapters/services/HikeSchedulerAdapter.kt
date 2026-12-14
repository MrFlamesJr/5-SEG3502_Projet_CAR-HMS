package seg3502.carhms.adapters.services

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.SendHikeReminderDto
import seg3502.carhms.application.usecases.CloseHike
import seg3502.carhms.application.usecases.SendHikeReminder
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import java.time.LocalDate

@Component
class HikeSchedulerAdapter(
    private val hikeRepository: HikeRepository,
    private val closeHike: CloseHike,
    private val sendHikeReminder: SendHikeReminder
) {
    // tous les jours : fermer les inscriptions échues et rappeler les randonnées de demain
    @Scheduled(cron = "\${carhms.jobs.cron}")
    fun runJobs() {
        val today = LocalDate.now()
        for (hike in hikeRepository.findAll()) {
            if ((hike.hikeStatus == HikeStatus.OPEN || hike.hikeStatus == HikeStatus.FULL) &&
                !today.isBefore(hike.registrationDeadline)
            ) {
                closeHike.closeHike(CloseHikeDto(hike.id))
            }
            if (hike.hikeStatus != HikeStatus.CANCELLED && hike.startDateTime.toLocalDate() == today.plusDays(1)) {
                sendHikeReminder.sendHikeReminder(SendHikeReminderDto(hike.id))
            }
        }
    }
}
