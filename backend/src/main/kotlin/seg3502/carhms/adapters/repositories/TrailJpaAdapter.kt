package seg3502.carhms.adapters.repositories

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.entities.Trail
import seg3502.carhms.domain.trails.repositories.TrailRepository

@Entity
@Table(name = "trail")
class TrailJpaEntity(
    @Id
    var id: String,
    var name: String,
    var type: String,
    var surface: String,
    var sector: String,
    var zone: String,
    var parkingAvailable: Boolean,
    var hikingAllowed: Boolean,
    var startPoint: String,
    @Enumerated(EnumType.STRING)
    var difficulty: Difficulty,
    @Enumerated(EnumType.STRING)
    var season: Season
)

interface TrailJpaRepository : JpaRepository<TrailJpaEntity, String> {
    fun findFirstByName(name: String): TrailJpaEntity?
}

@Repository
class TrailJpaAdapter(private val jpaRepository: TrailJpaRepository) : TrailRepository {
    override fun save(trail: Trail): Trail {
        jpaRepository.save(toEntity(trail))
        return trail
    }

    override fun find(id: String): Trail? = jpaRepository.findById(id).map { toDomain(it) }.orElse(null)

    override fun findByName(name: String): Trail? = jpaRepository.findFirstByName(name)?.let { toDomain(it) }

    private fun toEntity(trail: Trail) = TrailJpaEntity(
        id = trail.id,
        name = trail.name,
        type = trail.type,
        surface = trail.surface,
        sector = trail.sector,
        zone = trail.zone,
        parkingAvailable = trail.parkingAvailable,
        hikingAllowed = trail.hikingAllowed,
        startPoint = trail.startPoint,
        difficulty = trail.difficulty,
        season = trail.season
    )

    private fun toDomain(entity: TrailJpaEntity) = Trail(
        id = entity.id,
        name = entity.name,
        type = entity.type,
        surface = entity.surface,
        sector = entity.sector,
        zone = entity.zone,
        parkingAvailable = entity.parkingAvailable,
        hikingAllowed = entity.hikingAllowed,
        startPoint = entity.startPoint,
        difficulty = entity.difficulty,
        season = entity.season
    )
}
