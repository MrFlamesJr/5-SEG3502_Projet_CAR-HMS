package seg3502.carhms.adapters.repositories

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.OrganizerCertification
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.LocalDate

@Entity
@Table(name = "hiker")
class HikerJpaEntity(
    @Id
    var id: String,
    var userId: String,
    var email: String,
    var name: String,
    var phoneNumber: String,
    var homeAddress: String,
    var birthDate: LocalDate,
    var liabilityWaiverAccepted: Boolean,
    var guardianName: String?,
    @Enumerated(EnumType.STRING)
    var organizerLevel: Difficulty?,
    var emergencyContactName: String,
    var emergencyContactPhoneNumber: String,
    var certificateNumber: String?,
    var certificationIssueDate: LocalDate?,
    var certificationExpirationDate: LocalDate?,
    @Enumerated(EnumType.STRING)
    var skillLevel: SkillLevel,
    @Enumerated(EnumType.STRING)
    var membershipStatus: MembershipStatus
)

interface HikerJpaRepository : JpaRepository<HikerJpaEntity, String> {
    fun findFirstByEmailIgnoreCase(email: String): HikerJpaEntity?
    fun findByUserId(userId: String): HikerJpaEntity?
}

@Repository
class HikerJpaAdapter(private val jpaRepository: HikerJpaRepository) : HikerRepository {
    override fun save(hiker: Hiker): Hiker {
        jpaRepository.save(toEntity(hiker))
        return hiker
    }

    override fun find(id: String): Hiker? = jpaRepository.findById(id).map { toDomain(it) }.orElse(null)

    override fun findByEmail(email: String): Hiker? = jpaRepository.findFirstByEmailIgnoreCase(email)?.let { toDomain(it) }

    override fun findAll(): List<Hiker> = jpaRepository.findAll().map { toDomain(it) }

    private fun toEntity(hiker: Hiker) = HikerJpaEntity(
        id = hiker.id,
        userId = hiker.userId,
        email = hiker.email,
        name = hiker.name,
        phoneNumber = hiker.phoneNumber,
        homeAddress = hiker.homeAddress,
        birthDate = hiker.birthDate,
        liabilityWaiverAccepted = hiker.liabilityWaiverAccepted,
        guardianName = hiker.guardianName,
        organizerLevel = hiker.organizerLevel,
        emergencyContactName = hiker.emergencyContact.name,
        emergencyContactPhoneNumber = hiker.emergencyContact.phoneNumber,
        certificateNumber = hiker.organizerCertification?.certificateNumber,
        certificationIssueDate = hiker.organizerCertification?.issueDate,
        certificationExpirationDate = hiker.organizerCertification?.expirationDate,
        skillLevel = hiker.skillLevel,
        membershipStatus = hiker.membershipStatus
    )

    private fun toDomain(entity: HikerJpaEntity): Hiker {
        val certificateNumber = entity.certificateNumber
        val issueDate = entity.certificationIssueDate
        val expirationDate = entity.certificationExpirationDate
        val certification = if (certificateNumber != null && issueDate != null && expirationDate != null) {
            OrganizerCertification(certificateNumber, issueDate, expirationDate)
        } else {
            null
        }
        return Hiker(
            id = entity.id,
            userId = entity.userId,
            email = entity.email,
            name = entity.name,
            phoneNumber = entity.phoneNumber,
            homeAddress = entity.homeAddress,
            birthDate = entity.birthDate,
            liabilityWaiverAccepted = entity.liabilityWaiverAccepted,
            guardianName = entity.guardianName,
            organizerLevel = entity.organizerLevel,
            emergencyContact = EmergencyContact(entity.emergencyContactName, entity.emergencyContactPhoneNumber),
            organizerCertification = certification,
            skillLevel = entity.skillLevel,
            membershipStatus = entity.membershipStatus
        )
    }
}
