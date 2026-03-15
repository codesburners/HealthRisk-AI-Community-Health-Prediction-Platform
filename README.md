# Multi-Source Community Health Risk Prediction System

## Project Overview
This is a production-style Java Spring Boot backend designed for real-time community health monitoring, risk prediction, and medical resource optimization. It utilizes a deterministic rule-based engine to process multivariable data from health reports, environmental sensors, and wearable devices.

## 🛠 Technology Stack
- **Java 17** (JDK 17)
- **Spring Boot 3.2.1**
- **Oracle Database** (XE/Free Edition)
- **Spring Data JPA** (Hibernate)
- **Spring Doc / OpenAPI** (Swagger UI)
- **Lombok** (Data reduction)

## 🧱 Architecture
The system follows a **clean layered architecture**:
- **Controller Layer**: REST Endpoints for data retrieval.
- **Service Layer**: Orchestrates complex business flows and async tasks.
- **Engine Layer**: Encapsulates deterministic logic for risk scoring and resource allocation.
- **Repository Layer**: Abstraction over Oracle DB using JPA.
- **Entity Layer**: Normalized JPA models mapping to Oracle tables.

## 🔄 Core Modules

### 1. Data Ingestion (Async)
Simulates data collection from:
- **Health Reports**: Disease outbreaks, case counts.
- **Environmental Sensors**: AQI, Temperature, Humidity.
- **Wearables**: Heart rate, stress levels, body temperature.
Implemented using `ExecutorService` and `@Async` for high concurrency.

### 2. Risk Analysis Engine
A weighted scoring system:
- **Health Weight (50%)**: Based on reported cases relative to population.
- **Environmental Weight (30%)**: Focused on Air Quality and extreme weather.
- **Wearable Weight (20%)**: Signals of population-level physiological stress.

### 3. Medical Resource Optimization
Automatically allocates:
- Ambulances
- Mobile Clinics
- Vaccination Units
- Diagnostic Camps
Based on the calculated risk level (LOW/MEDIUM/HIGH) and regional population density.

### 4. Prediction Module
Utilizes historical trend analysis to forecast the risk of the next window, providing early warning capabilities.

## 🚀 Getting Started
1. **Database Setup**: Ensure Oracle DB is running and update `application.properties` with your credentials.
2. **Build**: Run `./mvnw clean install` (or use your IDE).
3. **Run**: Run `HealthRiskPredictionApplication.java`.
4. **Access UI**: Open `http://localhost:8080/index.html` for the premium dashboard.
5. **API Docs**: Open `http://localhost:8080/swagger-ui.html`.

## 📈 Internship Best Practices
- **Scalability**: Async processing handles high data volume.
- **Explainability**: Logic is deterministic (No "black-box" AI), perfect for system audits.
- **Reliability**: Transaction management and indexed database columns.
