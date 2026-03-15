"""
Generate synthetic training data for ML model.
Creates realistic training data with class overlap for robust model training.
Increased to 2000 records for better Random Forest performance.
"""
import pandas as pd
import numpy as np
from datetime import datetime, timedelta
import random

# Set random seed for reproducibility
np.random.seed(42)
random.seed(42)


def generate_synthetic_data(num_records=2000):
    """
    Generate synthetic training data that mimics real system behavior.
    Includes realistic class overlap at boundaries for better generalization.

    Args:
        num_records: Number of training records to generate
    """
    print(f"Generating {num_records} synthetic training records...")

    records = []

    # Define realistic ranges based on Indian districts
    regions = [
        {"name": "Chennai", "density": 26553.0, "pop": 7090000},
        {"name": "Coimbatore", "density": 7202.0, "pop": 1602000},
        {"name": "Madurai", "density": 5402.0, "pop": 1465000},
        {"name": "Tiruchirappalli", "density": 4855.0, "pop": 847000},
        {"name": "Salem", "density": 497.0, "pop": 832000},
        {"name": "Tirunelveli", "density": 460.0, "pop": 474000},
        {"name": "Erode", "density": 520.0, "pop": 521000},
        {"name": "Vellore", "density": 734.0, "pop": 186000},
        {"name": "Thanjavur", "density": 590.0, "pop": 223000},
        {"name": "Dindigul", "density": 393.0, "pop": 207000},
        {"name": "Kanchipuram", "density": 1100.0, "pop": 164000},
        {"name": "Cuddalore", "density": 515.0, "pop": 174000},
        {"name": "Nagapattinam", "density": 597.0, "pop": 160000},
        {"name": "Sivaganga", "density": 302.0, "pop": 133000},
        {"name": "Ramanathapuram", "density": 330.0, "pop": 131000},
        {"name": "Theni", "density": 348.0, "pop": 124000},
        {"name": "Nilgiris", "density": 300.0, "pop": 735000},
    ]

    for i in range(num_records):
        region = random.choice(regions)
        population_density = region["density"]

        # Determine risk level with realistic class overlap at boundaries
        risk_rand = random.random()

        if risk_rand < 0.30:
            risk_level = "LOW"
            total_cases = np.random.poisson(5)
            avg_aqi = np.random.normal(45, 20)
            avg_temp = np.random.normal(25, 3)
            avg_humidity = np.random.normal(50, 10)
            avg_stress = np.random.normal(2.5, 1.2)
            avg_body_temp = np.random.normal(36.8, 0.3)

        elif risk_rand < 0.65:
            risk_level = "MEDIUM"
            total_cases = np.random.poisson(30)
            avg_aqi = np.random.normal(110, 30)
            avg_temp = np.random.normal(30, 4)
            avg_humidity = np.random.normal(62, 12)
            avg_stress = np.random.normal(5.5, 1.5)
            avg_body_temp = np.random.normal(37.3, 0.5)

        else:
            risk_level = "HIGH"
            total_cases = np.random.poisson(85)
            avg_aqi = np.random.normal(210, 45)
            avg_temp = np.random.normal(34, 5)
            avg_humidity = np.random.normal(78, 12)
            avg_stress = np.random.normal(8.0, 1.2)
            avg_body_temp = np.random.normal(38.5, 0.7)

        # Add noise/overlap at class boundaries (10% of records)
        if random.random() < 0.10:
            # Add cross-class noise to make boundaries fuzzy
            avg_aqi += np.random.normal(0, 40)
            avg_stress += np.random.normal(0, 2)
            total_cases = max(0, int(total_cases + np.random.normal(0, 15)))

        # Clamp to realistic bounds
        total_cases = max(0, int(total_cases))
        avg_aqi = max(0, min(500, avg_aqi))
        avg_temp = max(10, min(50, avg_temp))
        avg_humidity = max(10, min(100, avg_humidity))
        avg_stress = max(0, min(10, avg_stress))
        avg_body_temp = max(35.5, min(41.0, avg_body_temp))

        # Case rate per population
        pop = region["pop"]
        case_rate = (total_cases * 100000.0) / pop if pop > 0 else 0

        record = {
            'risk_score_id': i + 1,
            'risk_level': risk_level,
            'region_id': regions.index(region) + 1,
            'population_density': population_density,
            'total_cases': total_cases,
            'case_rate': round(case_rate, 4),
            'avg_aqi': round(avg_aqi, 2),
            'avg_temperature': round(avg_temp, 2),
            'avg_humidity': round(avg_humidity, 2),
            'avg_stress': round(avg_stress, 2),
            'avg_body_temp': round(avg_body_temp, 2),
        }
        records.append(record)

    df = pd.DataFrame(records)

    output_file = 'training_data.csv'
    df.to_csv(output_file, index=False)
    print(f"\n[OK] Generated {len(df)} records -> {output_file}")
    print(f"\nRisk level distribution:")
    print(df['risk_level'].value_counts().to_string())
    print(f"\nFeature statistics:")
    print(df[['total_cases', 'avg_aqi', 'avg_stress', 'avg_body_temp']].describe().to_string())

    return df


if __name__ == "__main__":
    df = generate_synthetic_data(num_records=2000)
    print("\nNext step: Run 'python scripts/train_model.py' to train the model")
