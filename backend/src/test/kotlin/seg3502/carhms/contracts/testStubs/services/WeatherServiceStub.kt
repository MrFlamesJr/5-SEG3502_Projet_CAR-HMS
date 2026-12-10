package seg3502.carhms.contracts.testStubs.services

import seg3502.carhms.application.services.WeatherService
import seg3502.carhms.domain.weather.entities.Forecast
import java.time.LocalDate

class WeatherServiceStub : WeatherService {
    var forecast: Forecast? = null

    override fun getForecast(startPoint: String, date: LocalDate): Forecast? = forecast
}
