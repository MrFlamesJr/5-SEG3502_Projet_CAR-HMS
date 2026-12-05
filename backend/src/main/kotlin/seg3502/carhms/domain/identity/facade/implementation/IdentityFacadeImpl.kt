package seg3502.carhms.domain.identity.facade.implementation

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.services.DomainEventEmitter
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.events.UserAccountCreated
import seg3502.carhms.domain.identity.factories.UserAccountFactory
import seg3502.carhms.domain.identity.facade.IdentityFacade
import seg3502.carhms.domain.identity.repositories.UserAccountRepository
import java.util.Date
import java.util.UUID

// TODO point 6 : implémenter les opérations de la façade
// repositories, factories, services et eventEmitter dont elle a besoin en private var dans le constructeur, comme AuctionFacadeImpl dans l'exemple
class IdentityFacadeImpl(
    private val userAccountRepository: UserAccountRepository,
    private val userAccountFactory: UserAccountFactory,
    private val eventEmitter: DomainEventEmitter
) : IdentityFacade {
    override fun createUserAccount(hikerInfo: RegisterHikerDto): UserAccount {
        val account = userAccountFactory.createUserAccount(hikerInfo)
        userAccountRepository.save(account)
        eventEmitter.emit(UserAccountCreated(UUID.randomUUID(), Date(), account.id))
        return account
    }

    override fun findUserAccount(userId: String): UserAccount? = userAccountRepository.find(userId)

    override fun isAdministrator(userId: String): Boolean =
        userAccountRepository.find(userId)?.role == Role.ADMINISTRATOR
}
