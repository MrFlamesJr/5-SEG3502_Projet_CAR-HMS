package seg3502.carhms.adapters.repositories

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import seg3502.carhms.domain.hikers.entities.InvitationCode
import seg3502.carhms.domain.hikers.repositories.InvitationCodeRepository

@Entity
@Table(name = "invitation_code")
class InvitationCodeJpaEntity(
    @Id
    var code: String,
    var used: Boolean
)

interface InvitationCodeJpaRepository : JpaRepository<InvitationCodeJpaEntity, String>

@Repository
class InvitationCodeJpaAdapter(private val jpaRepository: InvitationCodeJpaRepository) : InvitationCodeRepository {
    override fun save(invitationCode: InvitationCode): InvitationCode {
        jpaRepository.save(toEntity(invitationCode))
        return invitationCode
    }

    override fun find(code: String): InvitationCode? = jpaRepository.findById(code).map { toDomain(it) }.orElse(null)

    private fun toEntity(invitationCode: InvitationCode) = InvitationCodeJpaEntity(invitationCode.code, invitationCode.used)

    private fun toDomain(entity: InvitationCodeJpaEntity) = InvitationCode(entity.code, entity.used)
}
