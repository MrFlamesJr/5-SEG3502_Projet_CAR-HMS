package seg3502.carhms.application.services

import seg3502.carhms.domain.weather.entities.Forecast
import java.time.LocalDate

// null si le service météo ne répond pas (feature send hike reminder)
interface WeatherService {
    fun getForecast(startPoint: String, date: LocalDate): Forecast?
}
