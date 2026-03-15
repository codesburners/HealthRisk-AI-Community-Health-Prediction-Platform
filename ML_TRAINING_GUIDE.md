# ML Model Training Guide
## Offline Training Process for Logistic Regression Model

---

## Overview

This guide describes how to train the Logistic Regression model offline using historical data from the Oracle database. The trained model parameters are then exported to JSON format for use by the Java application.

---

## Prerequisites

1. **Python 3.8+** with required libraries:
   ```bash
   pip install pandas numpy scikit-learn scipy
   ```

2. **Oracle Database Access** - Ability to query historical `RISK_SCORES` table

3. **Minimum Data**: At least 1000 historical risk score records (recommended: 6-12 months)

---

## Step 1: Data Export

### SQL Query to Export Training Data

Execute this query to export historical data with all required features:

```sql
-- Export training data with features
SELECT 
    rs.id as risk_score_id,
    rs.score as risk_score,
    rs.risk_level,
    rs.timestamp as risk_timestamp,
    r.id as region_id,
    r.population_density,
    -- Health features
    COALESCE(SUM(hr.reported_cases), 0) as total_cases,
    -- Environmental features
    AVG(ed.aqi) as avg_aqi,
    AVG(ed.temperature) as avg_temperature,
    AVG(ed.humidity) as avg_humidity,
    -- Wearable features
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
WHERE rs.timestamp >= SYSDATE - 180  -- Last 6 months
GROUP BY rs.id, rs.score, rs.risk_level, rs.timestamp, r.id, r.population_density
ORDER BY rs.timestamp
```

### Export to CSV

Save the query results to `training_data.csv` with headers.

---

## Step 2: Data Preprocessing

### Python Script: `preprocess_data.py`

```python
import pandas as pd
import numpy as np

# Load data
df = pd.read_csv('training_data.csv')

# Calculate derived features
df['case_rate'] = df['total_cases'] / df['population_density'].replace(0, 1)

# Handle missing values
df['avg_aqi'] = df['avg_aqi'].fillna(df['avg_aqi'].mean())
df['avg_temperature'] = df['avg_temperature'].fillna(25.0)
df['avg_humidity'] = df['avg_humidity'].fillna(50.0)
df['avg_stress'] = df['avg_stress'].fillna(0.0)
df['avg_body_temp'] = df['avg_body_temp'].fillna(37.0)

# Select features (8 features)
features = [
    'total_cases',      # F1
    'case_rate',        # F2
    'avg_aqi',          # F3
    'avg_temperature',  # F4
    'avg_humidity',     # F5
    'avg_stress',       # F6
    'avg_body_temp',    # F7
    'population_density' # F8
]

X = df[features].values
y = df['risk_level'].map({'LOW': 0, 'MEDIUM': 1, 'HIGH': 2}).values

# Calculate normalization parameters
feature_min = X.min(axis=0)
feature_max = X.max(axis=0)

# Save normalization params
normalization = {
    'min': feature_min.tolist(),
    'max': feature_max.tolist()
}

print("Feature ranges:")
for i, feat in enumerate(features):
    print(f"  {feat}: [{feature_min[i]:.2f}, {feature_max[i]:.2f}]")

# Normalize features
X_normalized = (X - feature_min) / (feature_max - feature_min + 1e-10)
X_normalized = np.clip(X_normalized, 0, 1)

# Save preprocessed data
np.savez('preprocessed_data.npz', X=X_normalized, y=y, 
         feature_min=feature_min, feature_max=feature_max)
```

---

## Step 3: Model Training

### Python Script: `train_model.py`

```python
import numpy as np
from sklearn.linear_model import LogisticRegression
from sklearn.model_selection import cross_val_score, train_test_split
from sklearn.metrics import classification_report, confusion_matrix
import json

# Load preprocessed data
data = np.load('preprocessed_data.npz')
X = data['X']
y = data['y']
feature_min = data['feature_min']
feature_max = data['feature_max']

# Split data
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42, stratify=y
)

# Train Logistic Regression
model = LogisticRegression(
    multi_class='multinomial',
    solver='lbfgs',
    max_iter=1000,
    random_state=42,
    C=1.0  # Regularization strength
)

model.fit(X_train, y_train)

# Evaluate model
train_score = model.score(X_train, y_train)
test_score = model.score(X_test, y_test)
cv_scores = cross_val_score(model, X_train, y_train, cv=5)

print(f"Training Accuracy: {train_score:.4f}")
print(f"Test Accuracy: {test_score:.4f}")
print(f"Cross-Validation Accuracy: {cv_scores.mean():.4f} (+/- {cv_scores.std() * 2:.4f})")

# Classification report
y_pred = model.predict(X_test)
print("\nClassification Report:")
print(classification_report(y_test, y_pred, 
                            target_names=['LOW', 'MEDIUM', 'HIGH']))

# Confusion matrix
print("\nConfusion Matrix:")
print(confusion_matrix(y_test, y_pred))

# Extract model parameters
coefficients = model.coef_  # Shape: (3 classes, 8 features)
intercepts = model.intercept_  # Shape: (3 classes,)

classes = ['LOW', 'MEDIUM', 'HIGH']

# Prepare JSON structure
model_params = {
    "modelVersion": "1.0",
    "trainedDate": pd.Timestamp.now().strftime("%Y-%m-%d"),
    "accuracy": float(test_score),
    "featureCount": 8,
    "classCount": 3,
    "classes": classes,
    "normalization": {
        "min": feature_min.tolist(),
        "max": feature_max.tolist()
    },
    "coefficients": {
        classes[i]: coefficients[i].tolist() for i in range(3)
    },
    "intercepts": {
        classes[i]: float(intercepts[i]) for i in range(3)
    }
}

# Save to JSON
with open('ml-model-params.json', 'w') as f:
    json.dump(model_params, f, indent=2)

print("\nModel parameters saved to ml-model-params.json")
print(f"Model accuracy: {test_score:.2%}")
```

---

## Step 4: Model Validation

### Validation Checklist

- [ ] **Accuracy > 85%** on test set
- [ ] **Cross-validation score** consistent (low variance)
- [ ] **Confusion matrix** shows balanced performance across classes
- [ ] **Feature importance** makes domain sense (check coefficients)
- [ ] **No overfitting** (train accuracy ≈ test accuracy)

### Feature Importance Analysis

```python
# Analyze feature importance
classes = ['LOW', 'MEDIUM', 'HIGH']
features = ['total_cases', 'case_rate', 'avg_aqi', 'avg_temperature', 
            'avg_humidity', 'avg_stress', 'avg_body_temp', 'population_density']

for i, class_name in enumerate(classes):
    print(f"\n{class_name} class coefficients:")
    for j, feat in enumerate(features):
        coef = coefficients[i][j]
        print(f"  {feat}: {coef:+.4f}")
```

**Expected Patterns**:
- HIGH risk: Positive coefficients for cases, AQI, stress, body temp
- LOW risk: Negative coefficients for risk factors
- MEDIUM risk: Moderate coefficients

---

## Step 5: Deploy Model

1. **Copy JSON file** to Java project:
   ```bash
   cp ml-model-params.json src/main/resources/
   ```

2. **Verify file format**:
   - Check JSON syntax
   - Verify 8 features in normalization
   - Verify 3 classes with 8 coefficients each

3. **Test in application**:
   - Start Spring Boot application
   - Check logs for "ML model loaded successfully"
   - Monitor prediction behavior

---

## Step 6: Retraining Schedule

### Recommended Retraining Frequency

- **Initial Training**: Use 6-12 months of historical data
- **Quarterly Retraining**: Every 3 months with new data
- **Trigger Retraining**: If accuracy drops below 80%

### Retraining Process

1. Export new data (last 6 months)
2. Combine with previous training data
3. Retrain model
4. Validate accuracy
5. Deploy new model parameters

---

## Troubleshooting

### Low Accuracy (< 80%)

**Possible Causes**:
- Insufficient training data (< 1000 records)
- Data quality issues (missing values, outliers)
- Feature scaling problems
- Class imbalance

**Solutions**:
- Collect more historical data
- Review data quality
- Adjust normalization ranges
- Use class weights in LogisticRegression

### Model Not Loading in Java

**Check**:
- JSON file syntax
- File location: `src/main/resources/ml-model-params.json`
- Parameter dimensions (8 features, 3 classes)
- Application logs for errors

### Predictions Seem Wrong

**Debug Steps**:
1. Check feature extraction in Java matches training
2. Verify normalization parameters
3. Compare Java predictions with Python predictions on same data
4. Review feature importance and coefficients

---

## Example Training Output

```
Training Accuracy: 0.8923
Test Accuracy: 0.8745
Cross-Validation Accuracy: 0.8689 (+/- 0.0234)

Classification Report:
              precision    recall  f1-score   support

         LOW       0.91      0.89      0.90       245
      MEDIUM       0.85      0.87      0.86       198
        HIGH       0.88      0.86      0.87       157

    accuracy                           0.87       600
   macro avg       0.88      0.87      0.88       600
weighted avg       0.88      0.87      0.88       600

Model parameters saved to ml-model-params.json
Model accuracy: 87.45%
```

---

## Population Calculation Accuracy

The model uses **population density** (people per km²) from the `Region` entity. The **case rate** is calculated as:

```
case_rate = total_cases / population_density
```

This provides a normalized metric that accounts for regional population differences, ensuring accurate risk assessment across regions with varying population sizes.

**Example**:
- Region A: 100 cases, density = 500 → case_rate = 0.2
- Region B: 100 cases, density = 1000 → case_rate = 0.1

Region A has higher risk per capita, correctly reflected in the feature.

---

## Contact & Support

For questions or issues with model training, refer to:
- `ML_INTEGRATION_PLAN.md` for integration details
- Application logs for runtime behavior
- Model parameter JSON file for coefficient analysis

