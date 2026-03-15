package com.community.health.risk.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.community.health.risk.dto.WhoApiResponse;
import com.community.health.risk.entity.WhoData;
import com.community.health.risk.repository.WhoDataRepository;

@Service
@Slf4j
public class WhoApiService {

    @Value("${who.gho.api.url}")
    private String apiUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private WhoDataRepository whoDataRepository;

    @Scheduled(fixedRate = 86400000) // Once a day
    public void fetchLatestHealthData() {
        log.info("Fetching latest data from WHO GHO API...");
        // Fetch Life Expectancy as an example
        fetchAndSaveIndicator("WHOSIS_000001");
    }

    private void fetchAndSaveIndicator(String indicatorCode) {
        try {
            String url = apiUrl + indicatorCode;
            WhoApiResponse response = restTemplate.getForObject(url, WhoApiResponse.class);

            if (response != null && response.getValue() != null) {
                log.info("Received {} records for indicator {}", response.getValue().size(), indicatorCode);

                response.getValue().stream()
                        .filter(v -> v.getTimeDim() != null && v.getNumericValue() != null)
                        .limit(50)
                        .forEach(v -> {
                            var existing = whoDataRepository.findByIndicatorCodeAndSpatialDimAndTimeDim(
                                    v.getIndicatorCode(), v.getSpatialDim(), v.getTimeDim());

                            WhoData data = existing.orElse(new WhoData());
                            data.setIndicatorCode(v.getIndicatorCode());
                            data.setSpatialDim(v.getSpatialDim());
                            data.setTimeDim(v.getTimeDim());
                            data.setNumericValue(v.getNumericValue());
                            whoDataRepository.save(data);
                        });
                log.info("Saved WHO data for indicator {}", indicatorCode);
            }
        } catch (Exception e) {
            log.error("Error fetching data from WHO API for indicator {}: {}", indicatorCode, e.getMessage());
        }
    }
}
