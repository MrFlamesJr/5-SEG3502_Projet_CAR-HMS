package seg3502.carhms.application.usecases.implementation

import seg3502.carhms.application.dtos.queries.BrowseHikesDto
import seg3502.carhms.application.dtos.queries.BrowseHikesForHikerDto
import seg3502.carhms.application.usecases.BrowseHikes

// TODO point 6 : coder selon le diagramme de séquence
// façades et services en private var dans le constructeur, comme CloseAuctionImpl dans l'exemple
class BrowseHikesImpl : BrowseHikes {
    override fun browseHikes(searchInfo: BrowseHikesDto): List<String> {
        TODO("point 6")
    }

    override fun browseHikesForHiker(hikerInfo: BrowseHikesForHikerDto): List<String> {
        TODO("point 6")
    }
}
