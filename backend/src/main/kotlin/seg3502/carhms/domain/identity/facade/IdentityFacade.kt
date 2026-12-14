package seg3502.carhms.domain.identity.facade

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.identity.entities.UserAccount

interface IdentityFacade {
    fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount
    fun findUserAccount(userId: String): UserAccount?
    fun isAdministrator(userId: String): Boolean
}
