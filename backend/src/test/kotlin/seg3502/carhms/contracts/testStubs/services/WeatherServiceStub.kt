package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.WeatherService
import seg3502.carhms.domain.weather.entities.Forecast
import java.time.LocalDate

// TODO point 6 : retourner ce que le step a choisi (pluie ou neige, pas de pluie, ou null si le service ne répond pas)
class WeatherServiceStub : WeatherService {
    override fun getForecast(startPoint: String, date: LocalDate): Forecast? {
        TODO("point 6")
    }
}
