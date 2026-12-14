package seg3502.carhms.domain.identity.repositories

import seg3502.carhms.domain.identity.entities.UserAccount

interface UserAccountRepository {
    fun save(userAccount: UserAccount): UserAccount
    fun find(id: String): UserAccount?
}
