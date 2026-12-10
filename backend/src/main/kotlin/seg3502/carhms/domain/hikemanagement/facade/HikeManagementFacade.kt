package seg3502.carhms.domain.hikemanagement.facade

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.CancelHikeDto
import seg3502.carhms.application.dtos.queries.CloseHikeDto
import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.domain.hikers.entities.Hiker
import seg3502.carhms.domain.hikemanagement.entities.Hike

// TODO point 6 : une fonction par opération que les Impl appellent dans les diagrammes, comme AuctionFacade dans l'exemple
interface HikeManagementFacade {
    fun createHike(hikeInfo: CreateHikeDto): String
    fun cancelHike(cancelInfo: CancelHikeDto)
    fun closeHike(closeInfo: CloseHikeDto)
    fun browseHikes(searchInfo: BrowseHikesDto): List<String>
    fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<String>
    fun findHike(hikeId: String): Hike?
    fun findConfirmedHikersForHike(hikeId: String): List<Hiker>
}
