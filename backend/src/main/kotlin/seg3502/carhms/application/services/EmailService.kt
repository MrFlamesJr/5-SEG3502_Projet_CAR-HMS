package seg3502.carhms.application.services

import seg3502.carhms.domain.notifications.entities.Email

interface EmailService {
    fun send(email: Email)
}
