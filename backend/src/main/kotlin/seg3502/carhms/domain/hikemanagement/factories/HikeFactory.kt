package seg3502.carhms.domain.hikemanagement.factories

import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.trails.entities.Difficulty

// le DTO donne trailName : trailId et difficulty viennent du Trail trouvé (comme aucItemId dans AuctionFactory)
// performedBy : le userId de l'organisateur, gardé dans le premier StatusChange
interface HikeFactory {
    fun createHike(hikeInfo: CreateHikeDto, trailId: String, difficulty: Difficulty, performedBy: String): Hike
}
