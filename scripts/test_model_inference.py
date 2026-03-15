"""
Test ML model inference with sample data.
This script simulates how the Java application uses the model.
Useful for verifying model behavior before deployment.
"""
import json
import numpy as np
import math

def load_model(json_file='ml-model-params.json'):
    """Load model parameters from JSON."""
    with open(json_file, 'r') as f:
        return json.load(f)

def normalize_features(features, norm_params):
    """Normalize features using min-max scaling."""
    min_vals = np.array(norm_params['min'])
    max_vals = np.array(norm_params['max'])
    
    normalized = (features - min_vals) / (max_vals - min_vals + 1e-10)
    return np.clip(normalized, 0, 1)

def calculate_logits(features, model_params):
    """Calculate logits (linear combination)."""
    coefficients = model_params['coefficients']
    intercepts = model_params['intercepts']
    classes = model_params['classes']
    
    logits = []
    for class_name in classes:
        intercept = intercepts[class_name]
        coeffs = np.array(coefficients[class_name])
        logit = intercept + np.sum(coeffs * features)
        logits.append(logit)
    
    return np.array(logits)

def softmax(logits):
    """Apply softmax function."""
    # Numerical stability: subtract max
    max_logit = np.max(logits)
    exp_logits = np.exp(logits - max_logit)
    sum_exp = np.sum(exp_logits)
    
    if sum_exp < 1e-10:
        return np.ones(len(logits)) / len(logits)
    
    return exp_logits / sum_exp

def calculate_ml_score(probabilities, classes):
    """Convert probabilities to risk score."""
    score = 0.0
    for i, class_name in enumerate(classes):
        prob = probabilities[i]
        if class_name == "HIGH":
            score += prob * 100.0
        elif class_name == "MEDIUM":
            score += prob * 50.0
        elif class_name == "LOW":
            score += prob * 10.0
    return max(0.0, min(100.0, score))

def predict(model_params, features):
    """Complete prediction pipeline."""
    # Normalize
    normalized = normalize_features(features, model_params['normalization'])
    
    # Calculate logits
    logits = calculate_logits(normalized, model_params)
    
    # Apply softmax
    probabilities = softmax(logits)
    
    # Calculate score
    ml_score = calculate_ml_score(probabilities, model_params['classes'])
    
    # Find predicted category
    max_idx = np.argmax(probabilities)
    predicted_category = model_params['classes'][max_idx]
    confidence = probabilities[max_idx]
    
    return {
        'ml_score': ml_score,
        'probabilities': probabilities,
        'logits': logits,
        'predicted_category': predicted_category,
        'confidence': confidence
    }

def test_samples():
    """Test model with sample scenarios."""
    print("="*60)
    print("ML Model Inference Test")
    print("="*60)
    
    # Load model
    try:
        model_params = load_model('ml-model-params.json')
    except FileNotFoundError:
        print("❌ Error: ml-model-params.json not found!")
        print("Please train the model first: python scripts/train_model.py")
        return
    
    print(f"✓ Model loaded: Version {model_params['modelVersion']}, Accuracy: {model_params['accuracy']*100:.2f}%")
    
    # Test scenarios
    test_cases = [
        {
            'name': 'LOW Risk Scenario',
            'features': [5, 0.01, 45, 22, 50, 2, 36.8, 500]  # Low cases, good AQI, normal stress
        },
        {
            'name': 'MEDIUM Risk Scenario',
            'features': [25, 0.05, 100, 28, 60, 5, 37.2, 500]  # Moderate cases, moderate AQI
        },
        {
            'name': 'HIGH Risk Scenario',
            'features': [80, 0.15, 200, 32, 75, 8, 38.5, 500]  # High cases, poor AQI, high stress
        }
    ]
    
    print("\n" + "="*60)
    print("Test Predictions")
    print("="*60)
    
    for test_case in test_cases:
        features = np.array(test_case['features'])
        result = predict(model_params, features)
        
        print(f"\n{test_case['name']}:")
        print(f"  Features: {test_case['features']}")
        print(f"  ML Score: {result['ml_score']:.2f}")
        print(f"  Predicted: {result['predicted_category']} (confidence: {result['confidence']:.2%})")
        print(f"  Probabilities: LOW={result['probabilities'][0]:.2%}, "
              f"MEDIUM={result['probabilities'][1]:.2%}, "
              f"HIGH={result['probabilities'][2]:.2%}")
    
    print("\n" + "="*60)
    print("✓ Inference test complete!")
    print("="*60)

if __name__ == "__main__":
    test_samples()

