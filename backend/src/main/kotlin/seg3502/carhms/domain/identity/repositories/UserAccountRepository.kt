package seg3502.carhms.domain.identity.repositories

import seg3502.carhms.domain.identity.entities.UserAccount

// TODO point 6 : save et find suffisent (register crée le compte, cancel hike lit le rôle avec find(userId)),
// ajouter une recherche seulement si un diagramme en demande une
interface UserAccountRepository {
    fun save(userAccount: UserAccount): UserAccount
    fun find(id: String): UserAccount?
}
