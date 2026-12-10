package seg3502.carhms.domain.notifications.facade.implementation

import seg3502.carhms.application.services.EmailService
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.notifications.entities.Email
import seg3502.carhms.domain.notifications.facade.NotificationFacade

// TODO point 6 : implémenter les opérations de la façade
// repositories, factories, services et eventEmitter dont elle a besoin en private var dans le constructeur, comme AuctionFacadeImpl dans l'exemple
class NotificationFacadeImpl(
    private val emailService: EmailService
) : NotificationFacade {
    override fun sendSignUpConfirmationEmail(hiker: Hiker, hike: Hike) {
        emailService.send(Email(hiker.email, "Your signup for ${hike.title} is confirmed."))
    }

    override fun sendWaitlistConfirmationEmail(hiker: Hiker, hike: Hike) {
        emailService.send(Email(hiker.email, "You are on the waitlist for ${hike.title}."))
    }

    override fun sendHikeReminderEmail(hiker: Hiker, hike: Hike, weatherWarning: Boolean) {
        val warning = if (weatherWarning) " Weather warning: rain or snow is forecast." else ""
        emailService.send(Email(hiker.email, "Reminder: ${hike.title} takes place tomorrow.$warning"))
    }

    override fun sendHikeCancellationEmail(hiker: Hiker, hike: Hike, reason: String) {
        emailService.send(Email(hiker.email, "${hike.title} was cancelled. Reason: $reason"))
    }
}
