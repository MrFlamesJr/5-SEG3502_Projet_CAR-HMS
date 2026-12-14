package seg3502.carhms.adapters.repositories

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikeregistration.repositories.SignUpRepository
import java.time.LocalDateTime

@Entity
@Table(name = "sign_up")
class SignUpJpaEntity(
    @Id
    var id: String,
    var hikerId: String,
    var hikeId: String,
    var signedUpAt: LocalDateTime,
    @Enumerated(EnumType.STRING)
    var signUpStatus: SignUpStatus
)

interface SignUpJpaRepository : JpaRepository<SignUpJpaEntity, String> {
    fun findByHikeId(hikeId: String): List<SignUpJpaEntity>
    fun findByHikerId(hikerId: String): List<SignUpJpaEntity>
}

@Repository
class SignUpJpaAdapter(private val jpaRepository: SignUpJpaRepository) : SignUpRepository {
    override fun save(signUp: SignUp): SignUp {
        jpaRepository.save(toEntity(signUp))
        return signUp
    }

    override fun find(id: String): SignUp? = jpaRepository.findById(id).map { toDomain(it) }.orElse(null)

    override fun findByHike(hikeId: String): List<SignUp> = jpaRepository.findByHikeId(hikeId).map { toDomain(it) }

    override fun findByHiker(hikerId: String): List<SignUp> = jpaRepository.findByHikerId(hikerId).map { toDomain(it) }

    private fun toEntity(signUp: SignUp) = SignUpJpaEntity(
        id = signUp.id,
        hikerId = signUp.hikerId,
        hikeId = signUp.hikeId,
        signedUpAt = signUp.signedUpAt,
        signUpStatus = signUp.signUpStatus
    )

    private fun toDomain(entity: SignUpJpaEntity) = SignUp(
        id = entity.id,
        hikerId = entity.hikerId,
        hikeId = entity.hikeId,
        signedUpAt = entity.signedUpAt,
        signUpStatus = entity.signUpStatus
    )
}
