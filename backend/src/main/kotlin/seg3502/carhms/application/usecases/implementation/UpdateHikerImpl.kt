package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.application.usecases.UpdateHiker
import seg3502.carhms.domain.hikers.facade.HikerFacade

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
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
}
