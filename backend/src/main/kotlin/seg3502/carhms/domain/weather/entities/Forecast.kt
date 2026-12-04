package seg3502.carhms.domain.weather.entities

import java.time.LocalDate

data class Forecast(
    val startPoint: String,
    val date: LocalDate,
    val rainOrSnow: Boolean
)
