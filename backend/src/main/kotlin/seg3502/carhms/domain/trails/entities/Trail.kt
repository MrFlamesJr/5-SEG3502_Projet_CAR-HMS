package seg3502.carhms.domain.trails.entities

class Trail(
    val id: String,
    val name: String,
    val type: String,
    val surface: String,
    val sector: String,
    val zone: String,
    val parkingAvailable: Boolean,
    val hikingAllowed: Boolean,
    val startPoint: String,
    val difficulty: Difficulty,
    val season: Season
)
