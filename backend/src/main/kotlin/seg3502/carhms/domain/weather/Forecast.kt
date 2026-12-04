package seg3502.carhms.domain.weather

import java.time.LocalDate

data class Forecast(
    val startPoint: String,
    val date: LocalDate,
    val rainOrSnow: Boolean
)
