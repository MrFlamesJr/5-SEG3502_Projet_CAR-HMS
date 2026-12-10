package seg3502.carhms.domain.notifications.facade.implementation

import seg3502.carhms.application.services.EmailService
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.notifications.entities.Email
import seg3502.carhms.domain.notifications.facade.NotificationFacade
import seg3502.carhms.domain.trails.entities.Trail

class NotificationFacadeImpl(
    private val emailService: EmailService
) : NotificationFacade {
    override fun sendConfirmationEmail(recipient: String) {
        val email = Email(recipient, "Your signup is confirmed.")
        emailService.send(email)
    }

    override fun sendWaitlistConfirmationEmail(recipient: String, position: Int) {
        val email = Email(recipient, "You are on the waitlist. Your position is $position.")
        emailService.send(email)
    }

    override fun sendCancellationEmail(recipient: String, reason: String) {
        val email = Email(recipient, "The hike is cancelled. Reason: $reason")
        emailService.send(email)
    }

    override fun sendReminderEmail(recipient: String, hike: Hike, trail: Trail, weatherWarning: Boolean) {
        var message = "Reminder: your hike is on ${hike.startDateTime.toLocalDate()}" +
            " at ${hike.startDateTime.toLocalTime()}, trail ${trail.name}, start point ${trail.startPoint}."
        if (weatherWarning) {
            message += " Weather warning: rain or snow is forecast."
        }
        val email = Email(recipient, message)
        emailService.send(email)
    }
}
