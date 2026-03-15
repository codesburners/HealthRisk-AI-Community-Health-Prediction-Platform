-- SQL Query to export training data from Oracle database
-- Run this query and export results to CSV file named 'training_data.csv'
-- 
-- Usage:
-- 1. Connect to Oracle database
-- 2. Run this query
-- 3. Export results to CSV with headers
-- 4. Use the CSV file with train_model.py

SELECT 
    rs.id as risk_score_id,
    rs.score as risk_score,
    rs.risk_level,
    rs.timestamp as risk_timestamp,
    r.id as region_id,
    r.population_density,
    -- Health features (aggregated over 24 hours before risk score)
    COALESCE(SUM(hr.reported_cases), 0) as total_cases,
    -- Environmental features (averaged over 24 hours)
    AVG(ed.aqi) as avg_aqi,
    AVG(ed.temperature) as avg_temperature,
    AVG(ed.humidity) as avg_humidity,
    -- Wearable features (averaged over 24 hours)
    AVG(ws.stress_level) as avg_stress,
    AVG(ws.avg_body_temp) as avg_body_temp
FROM RISK_SCORES rs
JOIN REGIONS r ON rs.region_id = r.id
LEFT JOIN HEALTH_REPORTS hr ON hr.region_id = r.id 
    AND hr.timestamp BETWEEN rs.timestamp - INTERVAL '24' HOUR AND rs.timestamp
LEFT JOIN ENVIRONMENTAL_DATA ed ON ed.region_id = r.id 
    AND ed.timestamp BETWEEN rs.timestamp - INTERVAL '24' HOUR AND rs.timestamp
LEFT JOIN WEARABLE_SUMMARY ws ON ws.region_id = r.id 
    AND ws.timestamp BETWEEN rs.timestamp - INTERVAL '24' HOUR AND rs.timestamp
WHERE rs.timestamp >= SYSDATE - 180  -- Last 6 months (adjust as needed)
GROUP BY rs.id, rs.score, rs.risk_level, rs.timestamp, r.id, r.population_density
HAVING COUNT(hr.id) > 0 OR COUNT(ed.id) > 0 OR COUNT(ws.id) > 0  -- Ensure we have some data
ORDER BY rs.timestamp;

-- Alternative query if you want to calculate case_rate in SQL:
/*
SELECT 
    rs.id as risk_score_id,
    rs.score as risk_score,
    rs.risk_level,
    r.id as region_id,
    r.population_density,
    COALESCE(SUM(hr.reported_cases), 0) as total_cases,
    CASE 
        WHEN r.population_density > 0 
        THEN COALESCE(SUM(hr.reported_cases), 0) / r.population_density 
        ELSE 0 
    END as case_rate,
    AVG(ed.aqi) as avg_aqi,
    AVG(ed.temperature) as avg_temperature,
    AVG(ed.humidity) as avg_humidity,
    AVG(ws.stress_level) as avg_stress,
    AVG(ws.avg_body_temp) as avg_body_temp
FROM RISK_SCORES rs
JOIN REGIONS r ON rs.region_id = r.id
LEFT JOIN HEALTH_REPORTS hr ON hr.region_id = r.id 
    AND hr.timestamp BETWEEN rs.timestamp - INTERVAL '24' HOUR AND rs.timestamp
LEFT JOIN ENVIRONMENTAL_DATA ed ON ed.region_id = r.id 
    AND ed.timestamp BETWEEN rs.timestamp - INTERVAL '24' HOUR AND rs.timestamp
LEFT JOIN WEARABLE_SUMMARY ws ON ws.region_id = r.id 
    AND ws.timestamp BETWEEN rs.timestamp - INTERVAL '24' HOUR AND rs.timestamp
WHERE rs.timestamp >= SYSDATE - 180
GROUP BY rs.id, rs.score, rs.risk_level, r.id, r.population_density
ORDER BY rs.timestamp;
*/


