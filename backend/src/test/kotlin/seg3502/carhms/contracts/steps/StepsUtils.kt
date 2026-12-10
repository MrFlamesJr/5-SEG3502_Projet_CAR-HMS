package seg3502.carhms.contracts.steps

import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.OrganizerCertification
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.entities.Trail
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

internal fun createHiker(
    id: String,
    membershipStatus: MembershipStatus = MembershipStatus.ACTIVE,
    skillLevel: SkillLevel = SkillLevel.INTERMEDIATE,
    email: String = "$id@example.com",
    userId: String = id
): Hiker = Hiker(
    id = id,
    userId = userId,
    email = email,
    name = id,
    phoneNumber = "555-0100",
    homeAddress = "100 Main Street",
    birthDate = LocalDate.now().minusYears(25),
    liabilityWaiverAccepted = true,
    guardianName = null,
    organizerLevel = null,
    emergencyContact = EmergencyContact("Emergency Contact", "555-0101"),
    organizerCertification = null,
    skillLevel = skillLevel,
    membershipStatus = membershipStatus
)

internal fun createHike(
    id: String,
    organizerId: String = "organizer-1",
    status: HikeStatus = HikeStatus.OPEN,
    capacity: Int = 10,
    difficulty: Difficulty = Difficulty.MODERATE,
    registrationDeadline: LocalDate = LocalDate.now().plusDays(2),
    startDateTime: LocalDateTime = LocalDateTime.now().plusDays(30),
    trailId: String = "trail-1"
): Hike = Hike(
    id = id,
    title = id,
    description = "Test hike",
    trailId = trailId,
    organizerId = organizerId,
    startDateTime = startDateTime,
    expectedDuration = Duration.ofHours(3),
    registrationDeadline = registrationDeadline,
    capacity = capacity,
    difficulty = difficulty,
    cancellationReason = null,
    hikeStatus = status
)

internal fun createTrail(
    id: String,
    name: String,
    difficulty: Difficulty = Difficulty.MODERATE,
    season: Season = Season.ALL_YEAR
): Trail = Trail(
    id = id,
    name = name,
    type = "Hiking",
    surface = "Natural",
    sector = "North",
    zone = "NCC",
    parkingAvailable = true,
    hikingAllowed = true,
    startPoint = "Trailhead",
    difficulty = difficulty,
    season = season
)

internal fun createSignUp(
    id: String,
    hikerId: String,
    hikeId: String,
    status: SignUpStatus,
    signedUpAt: LocalDateTime = LocalDateTime.now()
): SignUp = SignUp(id, hikerId, hikeId, signedUpAt, status)
