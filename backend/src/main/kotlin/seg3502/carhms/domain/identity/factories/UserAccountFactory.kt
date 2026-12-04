package seg3502.carhms.domain.identity.factories

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.identity.entities.UserAccount

// TODO point 6 : ajuster les paramètres selon le diagramme de register
interface UserAccountFactory {
    fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount
}
