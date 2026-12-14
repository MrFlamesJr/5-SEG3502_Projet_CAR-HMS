package seg3502.carhms.domain.hikeregistration.repositories

import seg3502.carhms.domain.hikeregistration.entities.SignUp

// cancel sign up donne hikerId et hikeId, pas l'id de l'inscription : filtrer le résultat de findByHike
interface SignUpRepository {
    fun save(signUp: SignUp): SignUp
    fun find(id: String): SignUp?

    // places restantes, déjà inscrit, liste d'attente, cancel hike, send hike reminder
    fun findByHike(hikeId: String): List<SignUp>

    // liste des inscriptions d'un randonneur
    fun findByHiker(hikerId: String): List<SignUp>
}
