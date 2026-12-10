package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.SendHikeReminderDto
import seg3502.carhms.application.usecases.SendHikeReminder
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import seg3502.carhms.domain.trails.facade.TrailFacade
import seg3502.carhms.domain.weather.facade.WeatherFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class SendHikeReminderImpl(
    private val hikeManagementFacade: HikeManagementFacade,
    private val trailFacade: TrailFacade,
    private val weatherFacade: WeatherFacade,
    private val notificationFacade: NotificationFacade
) : SendHikeReminder {
    override fun sendHikeReminder(reminderInfo: SendHikeReminderDto) {
        val hike = hikeManagementFacade.findHike(reminderInfo.hikeId)
            ?: throw IllegalArgumentException("Hike does not exist.")
        val trail = trailFacade.findTrail(hike.trailId)
            ?: throw IllegalStateException("Trail for hike ${hike.id} does not exist.")
        val forecast = weatherFacade.getForecast(trail.startPoint, hike.startDateTime.toLocalDate())
        val hasWeatherWarning = forecast?.rainOrSnow == true
        hikeManagementFacade.findConfirmedHikersForHike(hike.id).forEach { hiker ->
            notificationFacade.sendHikeReminderEmail(hiker, hike, hasWeatherWarning)
        }
    }
}
