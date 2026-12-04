package seg3502.carhms.application.services

import seg3502.carhms.domain.weather.entities.Forecast
import java.time.LocalDate

// TODO point 6 : ajuster selon le diagramme de send hike reminder
// null si le service météo ne répond pas (feature send hike reminder)
interface WeatherService {
    fun getForecast(startPoint: String, date: LocalDate): Forecast?
}
