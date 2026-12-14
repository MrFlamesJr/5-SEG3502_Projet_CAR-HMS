package seg3502.carhms.adapters.repositories

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.repositories.UserAccountRepository

@Entity
@Table(name = "user_account")
class UserAccountJpaEntity(
    @Id
    var id: String,
    @Column(unique = true)
    var email: String,
    var password: String,
    @Enumerated(EnumType.STRING)
    var role: Role
)

interface UserAccountJpaRepository : JpaRepository<UserAccountJpaEntity, String> {
    fun findByEmail(email: String): UserAccountJpaEntity?
}

@Repository
class UserAccountJpaAdapter(private val jpaRepository: UserAccountJpaRepository) : UserAccountRepository {
    override fun save(userAccount: UserAccount): UserAccount {
        jpaRepository.save(toEntity(userAccount))
        return userAccount
    }

    override fun find(id: String): UserAccount? = jpaRepository.findById(id).map { toDomain(it) }.orElse(null)

    private fun toEntity(userAccount: UserAccount) = UserAccountJpaEntity(
        id = userAccount.id,
        email = userAccount.email,
        password = userAccount.password,
        role = userAccount.role
    )

    private fun toDomain(entity: UserAccountJpaEntity) = UserAccount(
        id = entity.id,
        email = entity.email,
        password = entity.password,
        role = entity.role
    )
}
