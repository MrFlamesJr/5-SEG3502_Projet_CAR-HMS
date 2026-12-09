package seg3502.carhms.contracts.steps

import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.contracts.testStubs.repositories.HikeRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.HikerRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.SignUpRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.TrailRepositoryStub
import seg3502.carhms.contracts.testStubs.repositories.UserAccountRepositoryStub
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.hikemanagement.entities.HikeStatus
import seg3502.carhms.domain.hikeregistration.entities.SignUp
import seg3502.carhms.domain.hikeregistration.entities.SignUpStatus
import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.OrganizerCertification
import seg3502.carhms.domain.hikers.entities.SkillLevel
import seg3502.carhms.domain.identity.entities.Role
import seg3502.carhms.domain.identity.entities.UserAccount
import seg3502.carhms.domain.trails.entities.Difficulty
import seg3502.carhms.domain.trails.entities.Season
import seg3502.carhms.domain.trails.entities.Trail
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

object StepsUtils {
    // date des randonnées des tests : en été, l'an prochain
    val hikeDate: LocalDate = LocalDate.of(LocalDate.now().year + 1, 7, 10)

    fun createTrail(trailRepository: TrailRepositoryStub, id: String, name: String): Trail {
        val trail = Trail(
            id = id,
            name = name,
            type = "loop",
            surface = "dirt",
            sector = "sector 1",
            zone = "zone 1",
            parkingAvailable = true,
            hikingAllowed = true,
            startPoint = "parking $id",
            difficulty = Difficulty.MODERATE,
            season = Season.SUMMER
        )
        trailRepository.save(trail)
        return trail
    }

    fun createHiker(
        hikerRepository: HikerRepositoryStub,
        id: String,
        email: String = "$id@example.com",
        skillLevel: SkillLevel = SkillLevel.BEGINNER,
        membershipStatus: MembershipStatus = MembershipStatus.ACTIVE
    ): Hiker {
        val hiker = Hiker(
            id = id,
            userId = "user-$id",
            email = email,
            name = "Mario",
            phoneNumber = "613-555-0100",
            homeAddress = "1 Main Street",
            birthDate = LocalDate.of(1990, 1, 1),
            liabilityWaiverAccepted = true,
            guardianName = null,
            organizerLevel = null,
            emergencyContact = EmergencyContact("Daisy", "613-555-0199"),
            organizerCertification = null,
            skillLevel = skillLevel,
            membershipStatus = membershipStatus
        )
        hikerRepository.save(hiker)
        return hiker
    }

    fun createOrganizer(hikerRepository: HikerRepositoryStub, id: String): Hiker {
        val organizer = createHiker(hikerRepository, id, skillLevel = SkillLevel.EXPERT)
        organizer.organizerCertification = OrganizerCertification(
            "CERT-$id",
            hikeDate.minusYears(1),
            hikeDate.plusYears(1)
        )
        organizer.organizerLevel = Difficulty.DIFFICULT
        return organizer
    }

    fun createHike(
        hikeRepository: HikeRepositoryStub,
        id: String,
        start: LocalDateTime = hikeDate.atTime(9, 0),
        status: HikeStatus = HikeStatus.OPEN,
        capacity: Int = 5,
        difficulty: Difficulty = Difficulty.EASY,
        trailId: String = "trail-1",
        organizerId: String = "organizer-1"
    ): Hike {
        val hike = Hike(
            id = id,
            title = "Hike $id",
            description = "Description of $id",
            trailId = trailId,
            organizerId = organizerId,
            startDateTime = start,
            expectedDuration = Duration.ofHours(3),
            registrationDeadline = start.toLocalDate().minusDays(3),
            capacity = capacity,
            difficulty = difficulty,
            cancellationReason = null,
            hikeStatus = status
        )
        hikeRepository.save(hike)
        return hike
    }

    // les champs de Hike sont des val, donc on remplace la randonnée par une copie
    fun changeHike(
        hikeRepository: HikeRepositoryStub,
        hikeId: String,
        start: LocalDateTime? = null,
        deadline: LocalDate? = null,
        difficulty: Difficulty? = null
    ): Hike {
        val hike = hikeRepository.find(hikeId)!!
        val newHike = Hike(
            id = hike.id,
            title = hike.title,
            description = hike.description,
            trailId = hike.trailId,
            organizerId = hike.organizerId,
            startDateTime = start ?: hike.startDateTime,
            expectedDuration = hike.expectedDuration,
            registrationDeadline = deadline ?: hike.registrationDeadline,
            capacity = hike.capacity,
            difficulty = difficulty ?: hike.difficulty,
            cancellationReason = hike.cancellationReason,
            hikeStatus = hike.hikeStatus
        )
        newHike.statusChanges.addAll(hike.statusChanges)
        hikeRepository.save(newHike)
        return newHike
    }

    fun createSignUp(signUpRepository: SignUpRepositoryStub, hikerId: String, hikeId: String, status: SignUpStatus): SignUp {
        val signUp = SignUp(UUID.randomUUID().toString(), hikerId, hikeId, LocalDateTime.now(), status)
        signUpRepository.save(signUp)
        return signUp
    }

    fun createAdministrator(userAccountRepository: UserAccountRepositoryStub): UserAccount {
        val administrator = UserAccount("admin-1", "lakitu@example.com", "password", Role.ADMINISTRATOR)
        userAccountRepository.save(administrator)
        return administrator
    }

    // pour vérifier qu'un randonneur n'a pas changé
    data class HikerInfo(
        val email: String,
        val name: String,
        val phoneNumber: String,
        val homeAddress: String,
        val birthDate: LocalDate,
        val emergencyContact: EmergencyContact,
        val skillLevel: SkillLevel,
        val membershipStatus: MembershipStatus
    )

    fun hikerInfo(hiker: Hiker) = HikerInfo(
        hiker.email,
        hiker.name,
        hiker.phoneNumber,
        hiker.homeAddress,
        hiker.birthDate,
        hiker.emergencyContact,
        hiker.skillLevel,
        hiker.membershipStatus
    )

    fun registerHikerDto(
        invitationCode: String,
        email: String,
        birthDate: LocalDate,
        guardianName: String? = null,
        waiverAccepted: Boolean = true
    ) = RegisterHikerDto(
        invitationCode = invitationCode,
        email = email,
        password = "password",
        name = "Toadette",
        phoneNumber = "613-555-0101",
        homeAddress = "2 Main Street",
        birthDate = birthDate,
        emergencyContactName = "Daisy",
        emergencyContactPhoneNumber = "613-555-0102",
        skillLevel = "beginner",
        liabilityWaiverAccepted = waiverAccepted,
        guardianName = guardianName
    )

    fun updateHikerDto(hikerId: String) = UpdateHikerInformationDto(
        hikerId = hikerId,
        name = "Metal Mario",
        phoneNumber = "613-555-0111",
        homeAddress = "3 New Street",
        birthDate = LocalDate.of(1990, 1, 1),
        emergencyContactName = "Rosalina",
        emergencyContactPhoneNumber = "613-555-0122",
        skillLevel = "intermediate"
    )

    fun certificationDto(hikerId: String) = RecordOrganizerCertificationDto(
        hikerId = hikerId,
        certificateNumber = "CERT-1",
        issueDate = LocalDate.now().minusDays(1),
        expirationDate = LocalDate.now().plusYears(2),
        organizerLevel = "moderate"
    )

    fun createHikeDto(organizerId: String) = CreateHikeDto(
        organizerId = organizerId,
        title = "Morning hike",
        description = "A short hike",
        trailName = "Moo Moo Meadows",
        startDateTime = hikeDate.atTime(9, 0),
        expectedDuration = Duration.ofHours(3),
        registrationDeadline = hikeDate.minusDays(3),
        capacity = 10
    )

    // ex. "very difficult" devient VERY_DIFFICULT
    fun toDifficulty(text: String): Difficulty = Difficulty.valueOf(text.uppercase().replace(" ", "_"))
}
