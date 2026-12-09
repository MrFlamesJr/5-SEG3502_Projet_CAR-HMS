package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.EmailService
import seg3502.carhms.domain.notifications.entities.Email

class EmailServiceStub : EmailService {
    val sentEmails: MutableList<Email> = ArrayList()

    override fun send(email: Email) {
        sentEmails.add(email)
    }
}
