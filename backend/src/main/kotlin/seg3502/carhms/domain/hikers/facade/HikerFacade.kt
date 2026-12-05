package seg3502.carhms.domain.hikers.facade

import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface HikerFacade {
    fun registerHiker(hikerInfo: RegisterHikerDto): String
    fun updateHikerInformation(hikerInfo: UpdateHikerInformationDto)
    fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto)
    fun recordOrganizerCertification(certificationInfo: RecordOrganizerCertificationDto)
}
