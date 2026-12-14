package seg3502.carhms.domain.identity.factories

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.identity.entities.UserAccount

interface UserAccountFactory {
    fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount
}
