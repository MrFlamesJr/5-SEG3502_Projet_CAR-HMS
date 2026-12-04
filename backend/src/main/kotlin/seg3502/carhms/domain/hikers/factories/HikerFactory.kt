package seg3502.carhms.domain.hikers.factories

import seg3502.carhms.application.dtos.queries.RegisterHikerDto
import seg3502.carhms.domain.hikers.entities.Hiker

// TODO point 6 : ajuster les paramètres selon le diagramme de register
// userId vient du UserAccount créé juste avant (comme aucItemId dans AuctionFactory)
interface HikerFactory {
    fun createHiker(hikerInfo: RegisterHikerDto, userId: String): Hiker
}
