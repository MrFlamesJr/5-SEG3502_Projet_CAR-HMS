package seg3502.carhms.domain.hikers.facade

import seg3502.carhms.application.dtos.queries.HikerDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto

interface HikerFacade {
    fun registerHiker(hikerInfo: RegisterHikerDto): String
    fun updateHikerInformation(hikerInfo: UpdateHikerInformationDto)
    fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto)
    fun recordOrganizerCertification(certificationInfo: RecordOrganizerCertificationDto)
    fun getHiker(hikerId: String): HikerDto
    fun getHikers(): List<HikerDto>
}
