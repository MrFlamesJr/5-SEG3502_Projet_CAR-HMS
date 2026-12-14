package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.HikerDto
import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.application.usecases.UpdateHiker
import seg3502.carhms.domain.hikers.facade.HikerFacade

class UpdateHikerImpl(
    private val hikerFacade: HikerFacade
) : UpdateHiker {
    override fun updateHikerInformation(hikerInfo: UpdateHikerInformationDto) {
        hikerFacade.updateHikerInformation(hikerInfo)
    }

    override fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto) {
        hikerFacade.updateMembershipStatus(membershipInfo)
    }

    override fun recordOrganizerCertification(certificationInfo: RecordOrganizerCertificationDto) {
        hikerFacade.recordOrganizerCertification(certificationInfo)
    }

    override fun getHiker(hikerId: String): HikerDto = hikerFacade.getHiker(hikerId)

    override fun getHikers(): List<HikerDto> = hikerFacade.getHikers()
}
