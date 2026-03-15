package com.community.health.risk.engine;

import com.community.health.risk.entity.MedicalResource;
import com.community.health.risk.entity.RiskScore;
import org.springframework.stereotype.Component;

/**
 * Medical Resource Optimization Engine.
 *
 * Optimization Concept: Constrained Optimization
 * Maximizes health coverage subject to budget constraints.
 *
 * Objective: maximize Σ(resource_i × effectiveness_i)
 * Subject to: Σ(resource_i × cost_i) ≤ budget
 *
 * Budget is dynamically computed from risk score and population density.
 * Each resource type has a unit cost and effectiveness weight.
 */
@Component
public class MedicalOptimizationEngine {

    // Resource effectiveness weights (how much health coverage each unit provides)
    private static final double AMBULANCE_EFFECTIVENESS = 8.0;
    private static final double CLINIC_EFFECTIVENESS = 15.0;
    private static final double VACCINATION_EFFECTIVENESS = 12.0;
    private static final double DIAGNOSTIC_EFFECTIVENESS = 10.0;

    // Resource unit costs (relative cost per unit)
    private static final double AMBULANCE_COST = 5.0;
    private static final double CLINIC_COST = 20.0;
    private static final double VACCINATION_COST = 10.0;
    private static final double DIAGNOSTIC_COST = 15.0;

    /**
     * Optimizes resource allocation using constrained optimization.
     * Allocates resources to maximize coverage within a budget derived
     * from risk score and population density.
     */
    public MedicalResource optimizeAllocation(RiskScore currentRisk, Double populationDensity) {
        double riskScore = currentRisk.getScore();
        String level = currentRisk.getRiskLevel();

        MedicalResource resources = new MedicalResource();
        resources.setRegion(currentRisk.getRegion());

        // Step 1: Calculate dynamic budget based on risk and population
        double densityFactor = calculateDensityFactor(populationDensity);
        double budget = calculateBudget(riskScore, densityFactor);

        // Step 2: Greedy optimization — allocate resources by effectiveness/cost ratio
        // Sort by efficiency: effectiveness / cost (highest first)
        // Clinic: 15/20 = 0.75
        // Vaccination: 12/10 = 1.20 ← most efficient
        // Diagnostic: 10/15 = 0.67
        // Ambulance: 8/5 = 1.60 ← most efficient per cost

        double remainingBudget = budget;

        // Priority 1: Ambulances (highest efficiency ratio: 1.60)
        int ambulances = allocateResource(remainingBudget, AMBULANCE_COST,
                getMaxUnits("AMBULANCE", level));
        remainingBudget -= ambulances * AMBULANCE_COST;

        // Priority 2: Vaccination Units (efficiency: 1.20)
        int vaccinations = allocateResource(remainingBudget, VACCINATION_COST,
                getMaxUnits("VACCINATION", level));
        remainingBudget -= vaccinations * VACCINATION_COST;

        // Priority 3: Mobile Clinics (efficiency: 0.75, but high absolute
        // effectiveness)
        int clinics = allocateResource(remainingBudget, CLINIC_COST,
                getMaxUnits("CLINIC", level));
        remainingBudget -= clinics * CLINIC_COST;

        // Priority 4: Diagnostic Camps (efficiency: 0.67)
        int diagnostics = allocateResource(remainingBudget, DIAGNOSTIC_COST,
                getMaxUnits("DIAGNOSTIC", level));

        // Set optimized allocations
        resources.setAmbulances(ambulances);
        resources.setMobileClinics(clinics);
        resources.setVaccinationUnits(vaccinations);
        resources.setDiagnosticCamps(diagnostics);

        // Calculate total coverage score
        double coverage = (ambulances * AMBULANCE_EFFECTIVENESS)
                + (clinics * CLINIC_EFFECTIVENESS)
                + (vaccinations * VACCINATION_EFFECTIVENESS)
                + (diagnostics * DIAGNOSTIC_EFFECTIVENESS);

        // Set deployment status based on coverage
        if (coverage >= 80) {
            resources.setStatus("FULLY_DEPLOYED");
        } else if (coverage >= 40) {
            resources.setStatus("DEPLOYED");
        } else if (coverage > 0) {
            resources.setStatus("PARTIAL");
        } else {
            resources.setStatus("IDLE");
        }

        // Generate Dynamic Strategy Insight
        String strategy = generateStrategy(level, populationDensity, ambulances, vaccinations, clinics);
        resources.setStrategy(strategy);

        return resources;
    }

    private String generateStrategy(String riskLevel, Double density, int ambulances, int vaccines, int clinics) {
        StringBuilder sb = new StringBuilder();

        // Context
        if ("HIGH".equals(riskLevel)) {
            sb.append("CRITICAL RISK PROTOCOL: ");
        } else if ("MEDIUM".equals(riskLevel)) {
            sb.append("Pre-emptive Containment: ");
        } else {
            sb.append("Maintenance Mode: ");
        }

        // Logic explanation
        if (ambulances > 8 || (density != null && density > 5000)) {
            sb.append(
                    "High population density detected. Prioritizing high-mobility resource vectors (Ambulances) to mitigate localized risk spikes. ");
        } else if (vaccines > 5) {
            sb.append(
                    "Viral spread vectors dominant. Prioritizing mass immunization (Vaccines) to establish herd immunity barrier. ");
        } else if (clinics > 2) {
            sb.append("Healthcare access fragmentation detected. Deploying Mobile Clinics to bridge coverage gaps. ");
        } else {
            sb.append("Standard monitoring protocols active. ");
        }

        // Conclusion
        sb.append(String.format("Allocated %d rapid units and %d vaccine doses.", ambulances, vaccines * 2500));

        return sb.toString();

    }

    /**
     * Calculates population density factor for budget scaling.
     * Higher density → more resources needed.
     */
    private double calculateDensityFactor(Double populationDensity) {
        if (populationDensity == null || populationDensity <= 0)
            return 1.0;
        if (populationDensity > 10000)
            return 3.0;
        if (populationDensity > 5000)
            return 2.5;
        if (populationDensity > 2000)
            return 2.0;
        if (populationDensity > 500)
            return 1.5;
        return 1.0;
    }

    /**
     * Calculates the optimization budget based on risk score and density.
     * Budget = base × riskMultiplier × densityFactor
     */
    private double calculateBudget(double riskScore, double densityFactor) {
        // Base budget increases non-linearly with risk score
        double base = 20.0; // Minimum budget
        double riskMultiplier;

        if (riskScore >= 70) {
            riskMultiplier = 4.0 + (riskScore - 70) * 0.1; // 4.0 to 7.0
        } else if (riskScore >= 30) {
            riskMultiplier = 1.5 + (riskScore - 30) * 0.0625; // 1.5 to 4.0
        } else {
            riskMultiplier = 0.5 + riskScore * 0.033; // 0.5 to 1.5
        }

        return base * riskMultiplier * densityFactor;
    }

    /**
     * Allocates as many units as budget allows, up to a maximum.
     */
    private int allocateResource(double budget, double unitCost, int maxUnits) {
        if (budget <= 0 || unitCost <= 0)
            return 0;
        int affordable = (int) (budget / unitCost);
        return Math.min(affordable, maxUnits);
    }

    /**
     * Maximum resource units based on risk level (physical constraints).
     */
    private int getMaxUnits(String resourceType, String riskLevel) {
        boolean isHigh = "HIGH".equals(riskLevel);
        boolean isMedium = "MEDIUM".equals(riskLevel);

        switch (resourceType) {
            case "AMBULANCE":
                return isHigh ? 15 : isMedium ? 8 : 3;
            case "CLINIC":
                return isHigh ? 6 : isMedium ? 3 : 1;
            case "VACCINATION":
                return isHigh ? 10 : isMedium ? 5 : 1;
            case "DIAGNOSTIC":
                return isHigh ? 6 : isMedium ? 3 : 0;
            default:
                return 0;
        }
    }
}
