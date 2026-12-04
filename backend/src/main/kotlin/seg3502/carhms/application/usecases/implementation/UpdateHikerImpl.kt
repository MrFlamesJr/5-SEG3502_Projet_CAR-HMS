package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.RecordOrganizerCertificationDto
import seg3502.carhms.application.dtos.queries.UpdateHikerInformationDto
import seg3502.carhms.application.dtos.queries.UpdateMembershipStatusDto
import seg3502.carhms.application.usecases.UpdateHiker

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class UpdateHikerImpl : UpdateHiker {
    override fun updateHikerInformation(hikerInfo: UpdateHikerInformationDto) {
        TODO("point 6")
    }

    override fun updateMembershipStatus(membershipInfo: UpdateMembershipStatusDto) {
        TODO("point 6")
    }

    override fun recordOrganizerCertification(certificationInfo: RecordOrganizerCertificationDto) {
        TODO("point 6")
    }
}
