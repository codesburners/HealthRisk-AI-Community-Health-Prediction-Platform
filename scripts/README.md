# ML Model Training Scripts

This directory contains scripts for training and deploying the ML model.

## Quick Start

### Option 1: Generate Synthetic Data (Recommended for Initial Testing)

```bash
# Step 1: Generate synthetic training data
python scripts/generate_training_data.py

# Step 2: Train the model
python scripts/train_model.py

# Step 3: Verify the model
python scripts/verify_model.py

# Step 4: Copy to resources
cp ml-model-params.json src/main/resources/
```

### Option 2: Use Real Database Data

```bash
# Step 1: Export data from Oracle database
# Run scripts/export_from_database.sql in your database client
# Export results to training_data.csv

# Step 2: Train the model
python scripts/train_model.py

# Step 3: Verify and deploy
python scripts/verify_model.py
cp ml-model-params.json src/main/resources/
```

## Scripts Overview

### 1. `generate_training_data.py`
Generates synthetic training data with realistic feature distributions.
- Creates 1000 records by default
- Mimics real system behavior
- Useful for initial testing when historical data is limited

**Usage:**
```bash
python scripts/generate_training_data.py
```

**Output:** `training_data.csv`

### 2. `train_model.py`
Trains the Logistic Regression model and exports parameters.
- Loads training data from CSV
- Trains model with cross-validation
- Exports JSON parameters for Java application

**Usage:**
```bash
python scripts/train_model.py
```

**Output:** `ml-model-params.json`

**Requirements:**
- `training_data.csv` must exist
- Python packages: pandas, numpy, scikit-learn

### 3. `verify_model.py`
Validates model parameter file before deployment.
- Checks JSON format
- Verifies dimensions (8 features, 3 classes)
- Validates coefficient arrays

**Usage:**
```bash
python scripts/verify_model.py
python scripts/verify_model.py custom-model.json  # Custom file
```

### 4. `export_from_database.sql`
SQL query to export historical data from Oracle database.
- Aggregates features over 24-hour windows
- Joins all required tables
- Filters last 6 months of data

**Usage:**
1. Open in Oracle SQL Developer or similar
2. Execute query
3. Export results to CSV (with headers)
4. Save as `training_data.csv`

## Installation

### Python Requirements

```bash
pip install pandas numpy scikit-learn
```

### Verify Installation

```bash
python -c "import pandas, numpy, sklearn; print('All packages installed')"
```

## Training Workflow

### Initial Training (Synthetic Data)

1. **Generate Data:**
   ```bash
   python scripts/generate_training_data.py
   ```
   - Generates 1000 synthetic records
   - Creates realistic feature distributions
   - Output: `training_data.csv`

2. **Train Model:**
   ```bash
   python scripts/train_model.py
   ```
   - Trains Logistic Regression
   - Cross-validation accuracy > 85%
   - Output: `ml-model-params.json`

3. **Verify Model:**
   ```bash
   python scripts/verify_model.py
   ```
   - Validates JSON format
   - Checks dimensions
   - Output: Success/Error message

4. **Deploy:**
   ```bash
   cp ml-model-params.json src/main/resources/
   ```

### Retraining with Real Data

1. **Export from Database:**
   - Run `export_from_database.sql`
   - Export to `training_data.csv`
   - Ensure at least 1000 records

2. **Train:**
   ```bash
   python scripts/train_model.py
   ```

3. **Verify and Deploy:**
   ```bash
   python scripts/verify_model.py
   cp ml-model-params.json src/main/resources/
   ```

## Expected Output

### Training Output Example

```
============================================================
ML Model Training for Health Risk Prediction
============================================================
Loaded 1000 training records from training_data.csv

Feature ranges:
  total_cases          [    0.00,  150.00]
  case_rate            [    0.00,    2.50]
  avg_aqi              [   20.00,  280.00]
  avg_temperature      [   18.00,   38.00]
  avg_humidity         [   25.00,   85.00]
  avg_stress           [    0.00,   10.00]
  avg_body_temp        [   36.00,   39.50]
  population_density   [  300.00,  860.00]

============================================================
Training Logistic Regression Model
============================================================
Training set: 800 samples
Test set: 200 samples

Training model...
✓ Training Accuracy: 0.8925 (89.25%)
✓ Test Accuracy: 0.8750 (87.50%)
✓ Cross-Validation: 0.8689 (+/- 0.0234)

============================================================
Classification Report
============================================================
              precision    recall  f1-score   support

         LOW       0.91      0.89      0.90        65
      MEDIUM       0.85      0.87      0.86        60
        HIGH       0.88      0.86      0.87        75

    accuracy                           0.88       200
   macro avg       0.88      0.87      0.88       200
weighted avg       0.88      0.88      0.88       200

✓ Model parameters exported to ml-model-params.json
```

## Troubleshooting

### "training_data.csv not found"
- Run `generate_training_data.py` first, or
- Export data from database using `export_from_database.sql`

### Low Accuracy (< 80%)
- Increase training data size (2000+ records)
- Check data quality (missing values, outliers)
- Verify feature distributions are realistic

### Model Not Loading in Java
- Verify JSON file is in `src/main/resources/`
- Run `verify_model.py` to check format
- Check application logs for errors

### Import Errors
```bash
pip install --upgrade pandas numpy scikit-learn
```

## Next Steps After Training

1. **Copy Model File:**
   ```bash
   cp ml-model-params.json src/main/resources/
   ```

2. **Start Application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Verify in Logs:**
   Look for: `ML model loaded successfully. Version: 1.0, Accuracy: 87.50%`

4. **Monitor Predictions:**
   - Check debug logs for ML predictions
   - Compare ML scores with rule-based scores
   - Adjust weights in `application.properties` if needed

## Retraining Schedule

- **Initial**: Train on synthetic or historical data
- **Quarterly**: Retrain every 3 months with new data
- **Trigger**: Retrain if accuracy drops below 80%

## Support

For issues or questions:
- Check `ML_TRAINING_GUIDE.md` for detailed instructions
- Review `ML_INTEGRATION_PLAN.md` for technical details
- Check application logs for runtime errors


