package seg3502.carhms.adapters.services

import org.slf4j.LoggerFactory
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component
import seg3502.carhms.application.services.EmailService
import seg3502.carhms.domain.notifications.entities.Email

@Component
class EmailServiceAdapter(
    private val mailSender: JavaMailSender
) : EmailService {
    private val logger = LoggerFactory.getLogger(EmailServiceAdapter::class.java)

    override fun send(email: Email) {
        try {
            val message = SimpleMailMessage()
            message.setTo(email.recipient)
            message.text = email.message
            mailSender.send(message)
        } catch (e: Exception) {
            logger.warn("Could not send the email to {}: {}", email.recipient, e.message)
        }
    }
}
