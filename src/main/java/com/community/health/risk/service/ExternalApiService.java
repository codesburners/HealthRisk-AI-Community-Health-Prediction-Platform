package com.community.health.risk.service;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExternalApiService {

    private final RestTemplate restTemplate;

    @Data
    public static class WeatherData {
        private double temperature;
        private double humidity;
        private double aqi;
    }

    public WeatherData fetchRealTimeData(double lat, double lon) {
        WeatherData data = new WeatherData();
        try {
            // Open-Meteo for temp/humidity
            String weatherUrl = String.format(
                    "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m",
                    lat, lon);
            Map<String, Object> response = restTemplate.getForObject(weatherUrl, Map.class);
            if (response != null && response.containsKey("current")) {
                Map<String, Object> current = (Map<String, Object>) response.get("current");
                data.setTemperature(((Number) current.get("temperature_2m")).doubleValue());
                data.setHumidity(((Number) current.get("relative_humidity_2m")).doubleValue());
            }

            // Air Quality API for PM2.5 / AQI
            String airUrl = String.format(
                    "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%.4f&longitude=%.4f&current=pm2_5,us_aqi",
                    lat, lon);
            Map<String, Object> airResponse = restTemplate.getForObject(airUrl, Map.class);
            if (airResponse != null && airResponse.containsKey("current")) {
                Map<String, Object> current = (Map<String, Object>) airResponse.get("current");
                data.setAqi(((Number) current.get("us_aqi")).doubleValue());
            }

            log.info("Fetched real-time data for {}, {}: Temp={}, AQI={}", lat, lon, data.getTemperature(),
                    data.getAqi());
        } catch (Exception e) {
            log.warn("Failed to fetch real-time data for {}, {}, falling back to simulation.", lat, lon);
            // Fallback will be handled by caller
            return null;
        }
        return data;
    }
}
