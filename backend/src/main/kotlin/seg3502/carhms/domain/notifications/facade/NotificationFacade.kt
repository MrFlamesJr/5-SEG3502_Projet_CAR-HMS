package seg3502.carhms.domain.notifications.facade

import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikemanagement.entities.Hike

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface NotificationFacade {
    fun sendSignUpConfirmationEmail(hiker: Hiker, hike: Hike)
    fun sendWaitlistConfirmationEmail(hiker: Hiker, hike: Hike)
    fun sendHikeReminderEmail(hiker: Hiker, hike: Hike, weatherWarning: Boolean)
    fun sendHikeCancellationEmail(hiker: Hiker, hike: Hike, reason: String)
}
