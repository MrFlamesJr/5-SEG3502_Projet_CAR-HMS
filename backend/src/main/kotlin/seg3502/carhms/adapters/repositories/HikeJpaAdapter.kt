package seg3502.carhms.adapters.repositories

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OrderColumn
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikemanagement.entities.StatusChange
import seg3502.carhms.domain.hikemanagement.repositories.HikeRepository
import seg3502.carhms.domain.trails.entities.Difficulty
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

@Embeddable
class StatusChangeJpaEntity(
    @Enumerated(EnumType.STRING)
    var status: HikeStatus,
    var performedBy: String?
)

@Entity
@Table(name = "hike")
class HikeJpaEntity(
    @Id
    var id: String,
    var title: String,
    @Column(columnDefinition = "text")
    var description: String,
    var trailId: String,
    var organizerId: String,
    var startDateTime: LocalDateTime,
    var expectedDuration: Duration,
    var registrationDeadline: LocalDate,
    var capacity: Int,
    @Enumerated(EnumType.STRING)
    var difficulty: Difficulty,
    var cancellationReason: String?,
    @Enumerated(EnumType.STRING)
    var hikeStatus: HikeStatus,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "hike_status_change")
    @OrderColumn
    var statusChanges: MutableList<StatusChangeJpaEntity>
)

interface HikeJpaRepository : JpaRepository<HikeJpaEntity, String>

@Repository
class HikeJpaAdapter(private val jpaRepository: HikeJpaRepository) : HikeRepository {
    override fun save(hike: Hike): Hike {
        jpaRepository.save(toEntity(hike))
        return hike
    }

    override fun find(id: String): Hike? = jpaRepository.findById(id).map { toDomain(it) }.orElse(null)

    override fun findAll(): List<Hike> = jpaRepository.findAll().map { toDomain(it) }

    private fun toEntity(hike: Hike) = HikeJpaEntity(
        id = hike.id,
        title = hike.title,
        description = hike.description,
        trailId = hike.trailId,
        organizerId = hike.organizerId,
        startDateTime = hike.startDateTime,
        expectedDuration = hike.expectedDuration,
        registrationDeadline = hike.registrationDeadline,
        capacity = hike.capacity,
        difficulty = hike.difficulty,
        cancellationReason = hike.cancellationReason,
        hikeStatus = hike.hikeStatus,
        statusChanges = hike.statusChanges.map { StatusChangeJpaEntity(it.status, it.performedBy) }.toMutableList()
    )

    private fun toDomain(entity: HikeJpaEntity): Hike {
        val hike = Hike(
            id = entity.id,
            title = entity.title,
            description = entity.description,
            trailId = entity.trailId,
            organizerId = entity.organizerId,
            startDateTime = entity.startDateTime,
            expectedDuration = entity.expectedDuration,
            registrationDeadline = entity.registrationDeadline,
            capacity = entity.capacity,
            difficulty = entity.difficulty,
            cancellationReason = entity.cancellationReason,
            hikeStatus = entity.hikeStatus
        )
        hike.statusChanges.addAll(entity.statusChanges.map { StatusChange(it.status, it.performedBy) })
        return hike
    }
}
