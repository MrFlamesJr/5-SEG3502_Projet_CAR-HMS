package seg3502.carhms.contracts.testStubs.factories

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikers.factories.HikerFactory
import seg3502.carhms.domain.hikers.entities.EmergencyContact
import seg3502.carhms.domain.hikers.entities.MembershipStatus
import seg3502.carhms.domain.hikers.entities.SkillLevel
import java.util.UUID

// TODO point 6 : construire le Hiker comme AuctionFactoryStub dans l'exemple (id = UUID.randomUUID().toString())
class HikerFactoryStub : HikerFactory {
    override fun createHiker(hikerInfo: RegisterHikerDto, userId: String): Hiker {
        return Hiker(
            id = UUID.randomUUID().toString(),
            userId = userId,
            email = hikerInfo.email,
            name = hikerInfo.name,
            phoneNumber = hikerInfo.phoneNumber,
            homeAddress = hikerInfo.homeAddress,
            birthDate = hikerInfo.birthDate,
            liabilityWaiverAccepted = hikerInfo.liabilityWaiverAccepted,
            guardianName = hikerInfo.guardianName,
            organizerLevel = null,
            emergencyContact = EmergencyContact(
                hikerInfo.emergencyContactName,
                hikerInfo.emergencyContactPhoneNumber
            ),
            organizerCertification = null,
            skillLevel = SkillLevel.values().firstOrNull {
                it.name.equals(hikerInfo.skillLevel, ignoreCase = true)
            } ?: throw IllegalArgumentException("Skill level is invalid."),
            membershipStatus = MembershipStatus.ACTIVE
        )
    }
}
