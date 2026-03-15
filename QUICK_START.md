# Quick Start Guide - ML Model Training & Deployment

## 🚀 Fast Track (5 Minutes)

### Step 1: Generate Training Data
```bash
python scripts/generate_training_data.py
```
**Output:** `training_data.csv` (1000 synthetic records)

### Step 2: Train Model
```bash
python scripts/train_model.py
```
**Output:** `ml-model-params.json` (model parameters)

### Step 3: Verify Model
```bash
python scripts/verify_model.py
```
**Output:** Validation results

### Step 4: Deploy Model
```bash
cp ml-model-params.json src/main/resources/
```

### Step 5: Test Application
```bash
mvn spring-boot:run
```

**Look for in logs:**
```
ML model loaded successfully. Version: 1.0, Accuracy: 87.50%
```

---

## 📋 Detailed Steps

### Prerequisites

1. **Python 3.8+** installed
2. **Required packages:**
   ```bash
   pip install pandas numpy scikit-learn
   ```

### Step-by-Step

#### 1. Generate Synthetic Training Data

If you don't have historical data yet, generate synthetic data:

```bash
cd Community-health-prediction
python scripts/generate_training_data.py
```

**What it does:**
- Creates 1000 realistic training records
- Mimics real system behavior
- Generates features with proper correlations

**Output:** `training_data.csv`

#### 2. Train the Model

Train the Logistic Regression model:

```bash
python scripts/train_model.py
```

**What it does:**
- Loads training data
- Trains model with cross-validation
- Evaluates accuracy (target: > 85%)
- Exports parameters to JSON

**Output:** `ml-model-params.json`

**Expected output:**
```
✓ Training Accuracy: 0.8925 (89.25%)
✓ Test Accuracy: 0.8750 (87.50%)
✓ Model parameters exported to ml-model-params.json
```

#### 3. Verify Model Parameters

Before deploying, verify the model file:

```bash
python scripts/verify_model.py
```

**What it checks:**
- JSON format validity
- Correct dimensions (8 features, 3 classes)
- All required fields present

**Expected output:**
```
✓ All checks passed! Model is ready for deployment.
```

#### 4. Deploy Model to Application

Copy the model file to resources:

```bash
# Windows
copy ml-model-params.json src\main\resources\

# Linux/Mac
cp ml-model-params.json src/main/resources/
```

#### 5. Start Application

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

#### 6. Verify ML Integration

Check application logs for:

**Success:**
```
ML model loaded successfully. Version: 1.0, Accuracy: 87.50%
```

**If model missing:**
```
ML model file ml-model-params.json not found. ML predictions will be disabled.
```
*(This is OK - system falls back to rule-based only)*

#### 7. Monitor Predictions

Enable debug logging to see ML predictions:

In `application.properties`, ensure:
```properties
logging.level.com.community.health.risk=DEBUG
```

Look for log entries like:
```
ML Prediction - Rule Score: 45.23, ML Score: 52.18, Final: 47.89, Category: MEDIUM, Confidence: 0.78
```

---

## 🔄 Using Real Database Data

If you have historical data in the database:

### Step 1: Export Data

1. Open `scripts/export_from_database.sql` in Oracle SQL Developer
2. Execute the query
3. Export results to CSV (with headers)
4. Save as `training_data.csv` in project root

### Step 2: Train Model

```bash
python scripts/train_model.py
```

The script will use your real data instead of synthetic.

---

## ⚙️ Configuration

### ML Settings

Edit `src/main/resources/application.properties`:

```properties
# Enable/disable ML
ml.enabled=true

# Score fusion weights (must sum to 1.0)
ml.weight=0.4      # ML contribution
rule.weight=0.6   # Rule-based contribution
```

### Adjusting Weights

- **More ML influence:** Increase `ml.weight` (e.g., 0.5), decrease `rule.weight` (e.g., 0.5)
- **More rule-based:** Decrease `ml.weight` (e.g., 0.2), increase `rule.weight` (e.g., 0.8)
- **Disable ML:** Set `ml.enabled=false`

---

## ✅ Verification Checklist

After deployment, verify:

- [ ] Model file exists: `src/main/resources/ml-model-params.json`
- [ ] Application starts without errors
- [ ] Log shows: "ML model loaded successfully"
- [ ] Predictions are being made (check debug logs)
- [ ] No fallback warnings in logs
- [ ] Risk scores are being calculated
- [ ] Alerts are being generated (if risk is HIGH/MEDIUM)

---

## 🐛 Troubleshooting

### "Module not found" error
```bash
pip install pandas numpy scikit-learn
```

### "training_data.csv not found"
Run `python scripts/generate_training_data.py` first

### Model not loading
- Check file location: `src/main/resources/ml-model-params.json`
- Run `python scripts/verify_model.py` to validate format
- Check application logs for specific errors

### Low accuracy
- Increase training data size (2000+ records)
- Use real database data instead of synthetic
- Check feature distributions

### ML predictions not appearing
- Enable debug logging: `logging.level.com.community.health.risk=DEBUG`
- Wait for scheduled risk analysis (runs every 2 minutes)
- Check if `ml.enabled=true` in properties

---

## 📊 Expected Results

### Model Performance
- **Accuracy:** > 85% on test set
- **Inference Time:** < 1ms per prediction
- **Memory:** < 10KB for model parameters

### Application Behavior
- **Score Fusion:** Combines rule-based (60%) + ML (40%)
- **Fallback:** Uses rule-based only if ML unavailable
- **Logging:** Shows ML predictions in debug mode

---

## 📚 Additional Resources

- **Detailed Plan:** `ML_INTEGRATION_PLAN.md`
- **Training Guide:** `ML_TRAINING_GUIDE.md`
- **Integration Summary:** `ML_INTEGRATION_SUMMARY.md`
- **Scripts README:** `scripts/README.md`

---

## 🎯 Next Steps

1. **Monitor Performance:** Check prediction accuracy over time
2. **Retrain Quarterly:** Update model with new data every 3 months
3. **Tune Weights:** Adjust `ml.weight` based on performance
4. **Collect Feedback:** Compare ML predictions with actual outcomes

---

**Ready to go!** Follow the steps above to train and deploy your ML model. 🚀

