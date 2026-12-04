package seg3502.carhms.domain.hikemanagement.factories

import seg3502.carhms.application.dtos.queries.CreateHikeDto
import seg3502.carhms.domain.hikemanagement.entities.Hike
import seg3502.carhms.domain.trails.entities.Difficulty

// TODO point 6 : ajuster les paramètres selon le diagramme de create hike
// le DTO donne trailName : trailId et difficulty viennent du Trail trouvé (comme aucItemId dans AuctionFactory)
interface HikeFactory {
    fun createHike(hikeInfo: CreateHikeDto, trailId: String, difficulty: Difficulty): Hike
}
