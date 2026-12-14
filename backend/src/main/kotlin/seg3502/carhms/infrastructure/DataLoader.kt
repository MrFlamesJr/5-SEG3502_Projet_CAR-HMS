package seg3502.carhms.infrastructure

import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.core.io.ClassPathResource
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.InvitationCode
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.OrganizerCertification
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.hikers.repositories.HikerRepository
import seg3502.carhms.domain.hikers.repositories.InvitationCodeRepository
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.identity.repositories.UserAccountRepository
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.entities.Trail
import seg3502.carhms.domain.trails.repositories.TrailRepository
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import java.time.LocalDate

@Component
class DataLoader(
    private val trailRepository: TrailRepository,
    private val userAccountRepository: UserAccountRepository,
    private val hikerRepository: HikerRepository,
    private val invitationCodeRepository: InvitationCodeRepository,
    private val passwordEncoder: PasswordEncoder,
    private val objectMapper: ObjectMapper
) : ApplicationRunner {
    private val trailTypes = mapOf(
        1 to "Bike Lane / Bande cyclable",
        2 to "Forest Access Road / Chemin forestier",
        3 to "Parkway / Promenade",
        4 to "Multi-Use Pathway / Sentier polyvalent",
        5 to "Multi-Use Pathway Link / Lien de sentier polyvalent",
        6 to "Roadway / Route",
        7 to "Trail / Sentier",
        8 to "Trail Link / Lien de sentier",
        9 to "Segregated Pathway / Sentier divisé",
        10 to "Segregated Pathway Link / Lien de sentier divisé",
        11 to "Unknown / Inconnu"
    )

    override fun run(args: ApplicationArguments) {
        loadNccTrails()
        createTestAccounts()
    }

    // les sentiers du fichier GeoJSON de la CCN, sans doublons de nom
    private fun loadNccTrails() {
        val root = ClassPathResource("ncc_trails.geojson").inputStream.use { objectMapper.readTree(it) }
        val savedNames = HashSet<String>()
        for (feature in root.get("features")) {
            val properties = feature.get("properties")
            val name = properties.get("TRAIL_NAME").asString("").trim()
            if (name.isBlank() || name == "N/A" || name in savedNames) {
                continue
            }
            val difficulty = parseDifficulty(properties.get("DIFFICULTY").asString(""))
            val season = parseSeason(properties.get("SEASON").asString(""))
            if (difficulty == null || season == null) {
                continue
            }
            val objectId = properties.get("OBJECTID").asInt()
            val trail = Trail(
                id = objectId.toString(),
                name = name,
                type = trailTypes[properties.get("TRAIL_TYPE").asInt()] ?: trailTypes.getValue(11),
                surface = properties.get("SURFACE").asString(""),
                sector = properties.get("SECTOR").asString("").trim(),
                zone = properties.get("PORTFOLIO").asString(""),
                parkingAvailable = properties.get("PARKING").asString("") == "Y",
                hikingAllowed = true,
                startPoint = startPoint(feature.get("geometry")),
                difficulty = difficulty,
                season = season
            )
            trailRepository.save(trail)
            savedNames.add(name)
        }
    }

    private fun parseDifficulty(value: String): Difficulty? = when {
        value.startsWith("Easy") -> Difficulty.EASY
        value.startsWith("Most Difficult") -> Difficulty.VERY_DIFFICULT
        value.startsWith("Difficult") -> Difficulty.DIFFICULT
        else -> null
    }

    private fun parseSeason(value: String): Season? = when {
        value.startsWith("Year-Round") -> Season.ALL_YEAR
        value.startsWith("Summer") -> Season.SUMMER
        value.startsWith("Winter") -> Season.WINTER
        else -> null
    }

    // premier point de la géométrie, en "lat,lon" (le GeoJSON donne [lon, lat])
    private fun startPoint(geometry: JsonNode): String {
        val coordinates = geometry.get("coordinates")
        val point = if (geometry.get("type").asString() == "MultiLineString") coordinates.get(0).get(0) else coordinates.get(0)
        return "${point.get(1).asDouble()},${point.get(0).asDouble()}"
    }

    private fun createTestAccounts() {
        if (userAccountRepository.find("admin") != null) {
            return
        }
        userAccountRepository.save(
            UserAccount("admin", "admin@example.com", passwordEncoder.encode("admin123")!!, Role.ADMINISTRATOR)
        )
        userAccountRepository.save(
            UserAccount(
                "organisateur", "organisateur@example.com", passwordEncoder.encode("organisateur123")!!, Role.HIKER
            )
        )
        hikerRepository.save(
            Hiker(
                id = "hiker-organisateur",
                userId = "organisateur",
                email = "organisateur@example.com",
                name = "Organisateur Test",
                phoneNumber = "613-555-0101",
                homeAddress = "1 rue Test, Ottawa",
                birthDate = LocalDate.of(1990, 1, 1),
                liabilityWaiverAccepted = true,
                guardianName = null,
                organizerLevel = Difficulty.VERY_DIFFICULT,
                emergencyContact = EmergencyContact("Contact Test", "613-555-0199"),
                organizerCertification = OrganizerCertification(
                    "CERT-001", LocalDate.of(2026, 1, 1), LocalDate.of(2030, 12, 31)
                ),
                skillLevel = SkillLevel.EXPERT,
                membershipStatus = MembershipStatus.ACTIVE
            )
        )
        userAccountRepository.save(
            UserAccount(
                "randonneur", "randonneur@example.com", passwordEncoder.encode("randonneur123")!!, Role.HIKER
            )
        )
        hikerRepository.save(
            Hiker(
                id = "hiker-randonneur",
                userId = "randonneur",
                email = "randonneur@example.com",
                name = "Randonneur Test",
                phoneNumber = "613-555-0102",
                homeAddress = "2 rue Test, Ottawa",
                birthDate = LocalDate.of(1995, 1, 1),
                liabilityWaiverAccepted = true,
                guardianName = null,
                organizerLevel = null,
                emergencyContact = EmergencyContact("Contact Test", "613-555-0199"),
                organizerCertification = null,
                skillLevel = SkillLevel.INTERMEDIATE,
                membershipStatus = MembershipStatus.ACTIVE
            )
        )
        for (number in 1..5) {
            invitationCodeRepository.save(InvitationCode("CAIRN-00$number", false))
        }
    }
}
