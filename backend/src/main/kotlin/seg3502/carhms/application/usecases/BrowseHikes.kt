package seg3502.carhms.application.usecases

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.dtos.queries.HikeDto

interface BrowseHikes {
    fun browseHikes(searchInfo: BrowseHikesDto): List<HikeDto>
    fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<HikeDto>
}
