package seg3502.carhms.adapters.services

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import seg3502.carhms.application.services.WeatherService
import seg3502.carhms.domain.weather.entities.Forecast
import tools.jackson.databind.JsonNode
import java.time.Duration
import java.time.LocalDate

@Component
class WeatherServiceAdapter(
    @Value("\${carhms.weather.url}") private val weatherUrl: String
) : WeatherService {
    private val logger = LoggerFactory.getLogger(WeatherServiceAdapter::class.java)
    private val restClient: RestClient

    init {
        val requestFactory = SimpleClientHttpRequestFactory()
        requestFactory.setConnectTimeout(Duration.ofSeconds(5))
        requestFactory.setReadTimeout(Duration.ofSeconds(5))
        restClient = RestClient.builder().requestFactory(requestFactory).build()
    }

    // startPoint est "lat,lon"
    override fun getForecast(startPoint: String, date: LocalDate): Forecast? {
        try {
            val parts = startPoint.split(",")
            val url = "$weatherUrl?latitude=${parts[0]}&longitude=${parts[1]}&daily=precipitation_sum" +
                "&start_date=$date&end_date=$date&timezone=America/Toronto"
            val body = restClient.get().uri(url).retrieve().body(JsonNode::class.java)
            val precipitation = body!!.get("daily").get("precipitation_sum").get(0).asDouble()
            return Forecast(startPoint, date, precipitation > 0)
        } catch (e: Exception) {
            logger.warn("Could not get the forecast for {}: {}", startPoint, e.message)
            return null
        }
    }
}
