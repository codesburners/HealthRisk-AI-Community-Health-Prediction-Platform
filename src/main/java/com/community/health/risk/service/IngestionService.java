package com.community.health.risk.service;

import com.community.health.risk.entity.*;
import com.community.health.risk.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class IngestionService {

        private final RegionRepository regionRepository;
        private final HealthReportRepository healthReportRepository;
        private final EnvironmentalDataRepository environmentalDataRepository;
        private final WearableSummaryRepository wearableSummaryRepository;
        private final RiskScoreRepository riskScoreRepository;
        private final MedicalResourceRepository medicalResourceRepository;
        private final AlertRepository alertRepository;
        private final ExternalApiService externalApiService;
        private final RiskService riskService;

        private final Random random = new Random();

        @Scheduled(initialDelay = 60000, fixedRate = 60000) // Every minute, delayed start
        @org.springframework.context.event.EventListener(org.springframework.boot.context.event.ApplicationReadyEvent.class)
        @org.springframework.transaction.annotation.Transactional
        public void scheduleIngestion() {
                log.info("Starting scheduled data ingestion...");
                List<Region> regions = regionRepository.findAll();

                // Quality check: trigger reset if empty or legacy data exists
                // Legacy data check: count < 50 or regions named after states or missing
                // density
                boolean hasLegacyData = !regions.isEmpty() &&
                                (regions.size() < 50 || regions.stream()
                                                .anyMatch(r -> r.getName().equalsIgnoreCase(r.getState())
                                                                || r.getPopulationDensity() == null));

                if (regions.isEmpty() || hasLegacyData) {
                        log.warn("CRITICAL: Legacy or incomplete data detected. Resetting to full 50+ district sentinel structure. Current count: {}",
                                        regions.size());
                        performDataReset(true);
                        regions = regionRepository.findAll();
                        log.info("Sentinel Sync Complete: {} active nodes.", regions.size());
                }

                for (Region region : regions) {
                        ingestHealthData(region);
                        ingestEnvironmentalData(region);
                        ingestWearableData(region);
                }

                // Trigger immediate risk analysis after data ingestion
                try {
                        riskService.processRiskAnalysis();
                        log.info("Risk analysis triggered immediately after ingestion.");
                } catch (Exception e) {
                        log.error("Failed to trigger risk analysis: ", e);
                }

                log.info("Ingestion completed for {} regions.", regions.size());
        }

        @org.springframework.transaction.annotation.Transactional
        public void performDataReset(boolean forceClear) {
                if (forceClear) {
                        log.warn("Clearing database for fresh re-initialization.");
                        alertRepository.deleteAll();
                        healthReportRepository.deleteAll();
                        environmentalDataRepository.deleteAll();
                        wearableSummaryRepository.deleteAll();
                        medicalResourceRepository.deleteAll();
                        riskScoreRepository.deleteAll();
                        regionRepository.deleteAll();
                        regionRepository.flush();

                        initializeDefaultRegions();
                } else {
                        log.info("Region structure is valid, skipping re-initialization.");
                }
        }

        private void initializeDefaultRegions() {
                List<Region> districts = List.of(
                                // TAMIL NADU (38 Districts)
                                Region.builder().name("Chennai").district("Chennai").state("Tamil Nadu").city("Chennai")
                                                .populationCount(4646732L).latitude(13.0827).longitude(80.2707).build(),
                                Region.builder().name("Coimbatore").district("Coimbatore").state("Tamil Nadu")
                                                .city("Coimbatore").populationCount(3458045L).latitude(11.0168)
                                                .longitude(76.9558).build(),
                                Region.builder().name("Madurai").district("Madurai").state("Tamil Nadu").city("Madurai")
                                                .populationCount(3038252L).latitude(9.9252).longitude(78.1198).build(),
                                Region.builder().name("Salem").district("Salem").state("Tamil Nadu").city("Salem")
                                                .populationCount(3482056L).latitude(11.6643).longitude(78.1460).build(),
                                Region.builder().name("Tiruchirappalli").district("Trichy").state("Tamil Nadu")
                                                .city("Trichy").populationCount(2722290L).latitude(10.7905)
                                                .longitude(78.7047).build(),
                                Region.builder().name("Vellore").district("Vellore").state("Tamil Nadu").city("Vellore")
                                                .populationCount(3936331L).latitude(12.9165).longitude(79.1325).build(),
                                Region.builder().name("Erode").district("Erode").state("Tamil Nadu").city("Erode")
                                                .populationCount(2251744L).latitude(11.3410).longitude(77.7171).build(),
                                Region.builder().name("Thanjavur").district("Thanjavur").state("Tamil Nadu")
                                                .city("Thanjavur").populationCount(2405890L).latitude(10.7870)
                                                .longitude(79.1378).build(),
                                Region.builder().name("Tiruppur").district("Tiruppur").state("Tamil Nadu")
                                                .city("Tiruppur").populationCount(2479052L).latitude(11.1085)
                                                .longitude(77.3411).build(),
                                Region.builder().name("Kancheepuram").district("Kancheepuram").state("Tamil Nadu")
                                                .city("Kancheepuram").populationCount(3998252L).latitude(12.8342)
                                                .longitude(79.7036).build(),
                                Region.builder().name("Dharmapuri").district("Dharmapuri").state("Tamil Nadu")
                                                .city("Dharmapuri").populationCount(1506843L).latitude(12.1273)
                                                .longitude(78.1582).build(),
                                Region.builder().name("Sivaganga").district("Sivaganga").state("Tamil Nadu")
                                                .city("Sivaganga").populationCount(1339101L).latitude(9.8433)
                                                .longitude(78.4809).build(),
                                Region.builder().name("Theni").district("Theni").state("Tamil Nadu").city("Theni")
                                                .populationCount(1245899L).latitude(10.0101).longitude(77.4764).build(),
                                Region.builder().name("Cuddalore").district("Cuddalore").state("Tamil Nadu")
                                                .city("Cuddalore").populationCount(2605914L).latitude(11.7480)
                                                .longitude(79.7714).build(),

                                // KARNATAKA (31 Districts)
                                Region.builder().name("Bengaluru Urban").district("Bengaluru").state("Karnataka")
                                                .city("Bengaluru").populationCount(9621551L).latitude(12.9716)
                                                .longitude(77.5946).build(),
                                Region.builder().name("Mysuru").district("Mysuru").state("Karnataka").city("Mysuru")
                                                .populationCount(3001127L).latitude(12.2958).longitude(76.6394).build(),
                                Region.builder().name("Belagavi").district("Belagavi").state("Karnataka")
                                                .city("Belagavi").populationCount(4779661L).latitude(15.8497)
                                                .longitude(74.4977).build(),
                                Region.builder().name("Kalaburagi").district("Gulbarga").state("Karnataka")
                                                .city("Kalaburagi").populationCount(2566329L).latitude(17.3297)
                                                .longitude(76.8343).build(),
                                Region.builder().name("Hubballi-Dharwad").district("Dharwad").state("Karnataka")
                                                .city("Hubli").populationCount(1847023L).latitude(15.3647)
                                                .longitude(75.1240).build(),
                                Region.builder().name("Dakshina Kannada").district("Mangaluru").state("Karnataka")
                                                .city("Mangaluru").populationCount(2089649L).latitude(12.9141)
                                                .longitude(74.8560).build(),
                                Region.builder().name("Shivamogga").district("Shimoga").state("Karnataka")
                                                .city("Shimoga").populationCount(1752753L).latitude(13.9299)
                                                .longitude(75.5681).build(),
                                Region.builder().name("Udupi").district("Udupi").state("Karnataka").city("Udupi")
                                                .populationCount(1177361L).latitude(13.3409).longitude(74.7421).build(),
                                Region.builder().name("Tumakuru").district("Tumkur").state("Karnataka").city("Tumkur")
                                                .populationCount(2678980L).latitude(13.3392).longitude(77.1140).build(),
                                Region.builder().name("Ballari").district("Ballari").state("Karnataka").city("Ballari")
                                                .populationCount(2452595L).latitude(15.1394).longitude(76.9214).build(),
                                Region.builder().name("Chikkamagaluru").district("Chikkamagaluru").state("Karnataka")
                                                .city("Chikkamagaluru").populationCount(1137961L).latitude(13.3161)
                                                .longitude(75.7720).build(),
                                Region.builder().name("Kodagu").district("Kodagu").state("Karnataka").city("Madikeri")
                                                .populationCount(554519L).latitude(12.4244).longitude(75.7382).build(),

                                // KERALA (14 Districts)
                                Region.builder().name("Thiruvananthapuram").district("Trivandrum").state("Kerala")
                                                .city("Trivandrum").populationCount(3301427L).latitude(8.5241)
                                                .longitude(76.9366).build(),
                                Region.builder().name("Ernakulam").district("Kochi").state("Kerala").city("Kochi")
                                                .populationCount(3282388L).latitude(9.9312).longitude(76.2673).build(),
                                Region.builder().name("Kozhikode").district("Kozhikode").state("Kerala")
                                                .city("Kozhikode").populationCount(3086293L).latitude(11.2588)
                                                .longitude(75.7804).build(),
                                Region.builder().name("Malappuram").district("Malappuram").state("Kerala")
                                                .city("Malappuram").populationCount(4112920L).latitude(11.0510)
                                                .longitude(76.0711).build(),
                                Region.builder().name("Thrissur").district("Thrissur").state("Kerala").city("Thrissur")
                                                .populationCount(3121200L).latitude(10.5276).longitude(76.2144).build(),
                                Region.builder().name("Palakkad").district("Palakkad").state("Kerala").city("Palakkad")
                                                .populationCount(2809934L).latitude(10.7867).longitude(76.6547).build(),
                                Region.builder().name("Kollam").district("Kollam").state("Kerala").city("Kollam")
                                                .populationCount(2635375L).latitude(8.8932).longitude(76.6141).build(),
                                Region.builder().name("Alappuzha").district("Alappuzha").state("Kerala")
                                                .city("Alappuzha").populationCount(2127789L).latitude(9.4981)
                                                .longitude(76.3388).build(),
                                Region.builder().name("Idukki").district("Idukki").state("Kerala").city("Painavu")
                                                .populationCount(1108974L).latitude(9.8500).longitude(76.9667).build(),
                                Region.builder().name("Wayanad").district("Wayanad").state("Kerala").city("Kalpetta")
                                                .populationCount(817420L).latitude(11.6050).longitude(76.0828).build(),

                                // ANDHRA PRADESH (26 Districts)
                                Region.builder().name("Visakhapatnam").district("Visakhapatnam").state("Andhra Pradesh")
                                                .city("Vizag").populationCount(4290589L).latitude(17.6868)
                                                .longitude(83.2185).build(),
                                Region.builder().name("Vijayawada").district("NTR").state("Andhra Pradesh")
                                                .city("Vijayawada").populationCount(4517398L).latitude(16.5062)
                                                .longitude(80.6480).build(),
                                Region.builder().name("Guntur").district("Guntur").state("Andhra Pradesh")
                                                .city("Guntur").populationCount(4887813L).latitude(16.3067)
                                                .longitude(80.4365).build(),
                                Region.builder().name("Tirupati").district("Tirupati").state("Andhra Pradesh")
                                                .city("Tirupati").populationCount(4174064L).latitude(13.6288)
                                                .longitude(79.4192).build(),
                                Region.builder().name("Kurnool").district("Kurnool").state("Andhra Pradesh")
                                                .city("Kurnool").populationCount(4053463L).latitude(15.8281)
                                                .longitude(78.0373).build(),
                                Region.builder().name("Nellore").district("Nellore").state("Andhra Pradesh")
                                                .city("Nellore").populationCount(2963557L).latitude(14.4426)
                                                .longitude(79.9865).build(),
                                Region.builder().name("Kakinada").district("Kakinada").state("Andhra Pradesh")
                                                .city("Kakinada").populationCount(2021588L).latitude(16.9891)
                                                .longitude(82.2475).build(),
                                Region.builder().name("Ananthapuramu").district("Ananthapuramu").state("Andhra Pradesh")
                                                .city("Anantapur").populationCount(4081148L).latitude(14.6819)
                                                .longitude(77.6006).build(),

                                // TELANGANA (33 Districts)
                                Region.builder().name("Hyderabad").district("Hyderabad").state("Telangana")
                                                .city("Hyderabad").populationCount(6731790L).latitude(17.3850)
                                                .longitude(78.4867).build(),
                                Region.builder().name("Warangal").district("Warangal").state("Telangana")
                                                .city("Warangal").populationCount(3512576L).latitude(17.9689)
                                                .longitude(79.5941).build(),
                                Region.builder().name("Nizamabad").district("Nizamabad").state("Telangana")
                                                .city("Nizamabad").populationCount(1571022L).latitude(18.6725)
                                                .longitude(78.0941).build(),
                                Region.builder().name("Karimnagar").district("Karimnagar").state("Telangana")
                                                .city("Karimnagar").populationCount(1005711L).latitude(18.4386)
                                                .longitude(79.1288).build(),
                                Region.builder().name("Khammam").district("Khammam").state("Telangana").city("Khammam")
                                                .populationCount(2797370L).latitude(17.2473).longitude(80.1514).build(),
                                Region.builder().name("Mahbubnagar").district("Mahbubnagar").state("Telangana")
                                                .city("Mahbubnagar").populationCount(1318110L).latitude(16.7367)
                                                .longitude(77.9889).build(),
                                Region.builder().name("Rangareddy").district("Rangareddy").state("Telangana")
                                                .city("Hyderabad").populationCount(5296741L).latitude(17.4334)
                                                .longitude(78.3844).build(),
                                Region.builder().name("Nalgonda").district("Nalgonda").state("Telangana")
                                                .city("Nalgonda").populationCount(1618416L).latitude(17.0575)
                                                .longitude(79.2687).build());

                // Calculate mock density before saving prevent NPE in optimization engine
                districts.forEach(d -> {
                        if (d.getPopulationDensity() == null) {
                                // Approx density based on generic district size ~850 sq km
                                d.setPopulationDensity(d.getPopulationCount() / 850.0);
                        }
                });

                regionRepository.saveAll(districts);
                log.info("Initialized {} districts across South India.", districts.size());
        }

        @Async
        public void ingestHealthData(Region region) {
                // Normal state: very few baseline cases (0-2). 3% chance of localized spike.
                boolean isEvent = random.nextInt(100) < 3;
                int cases = isEvent ? (5 + random.nextInt(10)) : (random.nextInt(100) < 10 ? 1 : 0);

                HealthReport report = HealthReport.builder()
                                .region(region)
                                .diseaseName("Seasonal Flu")
                                .reportedCases(cases)
                                .timestamp(LocalDateTime.now())
                                .severity(cases > 10 ? "HIGH" : (cases > 3 ? "MODERATE" : "LOW"))
                                .build();
                healthReportRepository.save(report);
        }

        @Async
        public void ingestEnvironmentalData(Region region) {
                ExternalApiService.WeatherData realData = externalApiService.fetchRealTimeData(region.getLatitude(),
                                region.getLongitude());

                double temp, hum, aqi;
                if (realData != null) {
                        temp = realData.getTemperature();
                        hum = realData.getHumidity();
                        aqi = realData.getAqi();
                } else {
                        // Healthy baseline simulation
                        temp = 25 + random.nextDouble() * 5;
                        hum = 45 + random.nextDouble() * 15;
                        aqi = 30 + random.nextDouble() * 40; // 30-70 AQI is good/moderate
                }

                EnvironmentalData data = EnvironmentalData.builder()
                                .region(region)
                                .temperature(temp)
                                .humidity(hum)
                                .airQualityIndex(aqi)
                                .timestamp(LocalDateTime.now())
                                .build();
                environmentalDataRepository.save(data);
        }

        @Async
        public void ingestWearableData(Region region) {
                // Normal physiological baseline
                double hr = 65 + random.nextDouble() * 10;
                double temp = 36.6 + random.nextDouble() * 0.4;
                double stress = 1 + random.nextDouble() * 2;

                WearableSummary summary = WearableSummary.builder()
                                .region(region)
                                .avgHeartRate(hr)
                                .avgBodyTemperature(temp)
                                .avgStressLevel(stress)
                                .timestamp(LocalDateTime.now())
                                .build();
                wearableSummaryRepository.save(summary);
        }
}
