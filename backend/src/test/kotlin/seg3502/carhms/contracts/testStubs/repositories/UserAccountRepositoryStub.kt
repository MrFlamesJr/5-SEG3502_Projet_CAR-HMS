package seg3502.carhms.contracts.testStubs.repositories

import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.repositories.UserAccountRepository

class UserAccountRepositoryStub : UserAccountRepository {
    private val userAccounts: MutableMap<String, UserAccount> = HashMap()

    override fun save(userAccount: UserAccount): UserAccount {
        userAccounts[userAccount.id] = userAccount
        return userAccount
    }

    override fun find(id: String): UserAccount? = userAccounts[id]
}
