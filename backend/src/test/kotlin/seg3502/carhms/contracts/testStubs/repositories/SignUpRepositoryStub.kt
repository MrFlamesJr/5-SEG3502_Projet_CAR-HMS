package seg3502.carhms.contracts.testStubs.repositories

import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository

class SignUpRepositoryStub : SignUpRepository {
    private val signUps: MutableMap<String, SignUp> = HashMap()

    override fun save(signUp: SignUp): SignUp {
        signUps[signUp.id] = signUp
        return signUp
    }

    override fun find(id: String): SignUp? = signUps[id]

    override fun findByHike(hikeId: String): List<SignUp> = signUps.values.filter { it.hikeId == hikeId }

    override fun findByHiker(hikerId: String): List<SignUp> = signUps.values.filter { it.hikerId == hikerId }
}
