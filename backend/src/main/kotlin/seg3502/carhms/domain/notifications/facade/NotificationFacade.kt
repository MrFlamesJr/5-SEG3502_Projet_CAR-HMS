package seg3502.carhms.domain.notifications.facade

import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.trails.entities.Trail

interface NotificationFacade {
    fun sendConfirmationEmail(recipient: String)
    fun sendWaitlistConfirmationEmail(recipient: String, position: Int)
    fun sendCancellationEmail(recipient: String, reason: String)
    fun sendReminderEmail(recipient: String, hike: Hike, trail: Trail, weatherWarning: Boolean)
}
