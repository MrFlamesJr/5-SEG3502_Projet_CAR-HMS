package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.HikeDto
import seg3502.carhms.application.usecases.BrowseHikes
import seg3502.carhms.domain.hikemanagement.facade.HikeManagementFacade

class BrowseHikesImpl(
    private val hikeManagementFacade: HikeManagementFacade
) : BrowseHikes {
    override fun browseHikes(searchInfo: BrowseHikesDto): List<HikeDto> =
        hikeManagementFacade.browseHikes(searchInfo)

    override fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<HikeDto> =
        hikeManagementFacade.browseHikesForHiker(hikerInfo)
}
