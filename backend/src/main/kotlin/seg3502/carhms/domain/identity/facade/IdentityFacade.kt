package seg3502.carhms.domain.identity.facade

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.identity.entities.UserAccount

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface IdentityFacade {
    fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount
    fun findUserAccount(userId: String): UserAccount?
    fun isAdministrator(userId: String): Boolean
}
