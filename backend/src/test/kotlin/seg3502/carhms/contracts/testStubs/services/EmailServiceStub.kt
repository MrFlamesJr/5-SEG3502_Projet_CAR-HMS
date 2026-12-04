package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.EmailService
import seg3502.carhms.domain.notifications.entities.Email

// TODO point 6 : garder les courriels dans une liste comme EventEmitterStub, pour que les steps vérifient les courriels des features
class EmailServiceStub : EmailService {
    override fun send(email: Email) {
        TODO("point 6")
    }
}
