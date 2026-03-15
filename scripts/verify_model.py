"""
Verify ML model parameters before deployment.
Checks JSON format, dimensions, and basic sanity checks.
"""
import json
import sys
import os

def verify_model(json_file='ml-model-params.json'):
    """Verify model parameter file."""
    print("="*60)
    print("ML Model Parameter Verification")
    print("="*60)
    
    if not os.path.exists(json_file):
        print(f"[ERROR] {json_file} not found!")
        return False
    
    try:
        with open(json_file, 'r') as f:
            params = json.load(f)
    except json.JSONDecodeError as e:
        print(f"[ERROR] Invalid JSON format: {e}")
        return False
    
    print(f"[OK] JSON file loaded successfully")
    
    # Check required fields
    required_fields = ['modelVersion', 'trainedDate', 'accuracy', 'featureCount', 
                      'classCount', 'classes', 'normalization', 'coefficients', 'intercepts']
    missing_fields = [f for f in required_fields if f not in params]
    if missing_fields:
        print(f"[ERROR] Missing required fields: {missing_fields}")
        return False
    
    print(f"[OK] All required fields present")
    
    # Check dimensions
    if params['featureCount'] != 8:
        print(f"[ERROR] Expected 8 features, got {params['featureCount']}")
        return False
    
    if params['classCount'] != 3:
        print(f"[ERROR] Expected 3 classes, got {params['classCount']}")
        return False
    
    if len(params['classes']) != 3:
        print(f"[ERROR] Expected 3 class names, got {len(params['classes'])}")
        return False
    
    print(f"[OK] Dimensions correct (8 features, 3 classes)")
    
    # Check normalization
    norm = params['normalization']
    if 'min' not in norm or 'max' not in norm:
        print(f"[ERROR] Normalization missing min/max")
        return False
    
    if len(norm['min']) != 8 or len(norm['max']) != 8:
        print(f"[ERROR] Normalization arrays must have 8 elements")
        return False
    
    print(f"[OK] Normalization parameters valid")
    
    # Check coefficients
    coeffs = params['coefficients']
    if len(coeffs) != 3:
        print(f"[ERROR] Expected 3 coefficient arrays, got {len(coeffs)}")
        return False
    
    for class_name in params['classes']:
        if class_name not in coeffs:
            print(f"[ERROR] Missing coefficients for class: {class_name}")
            return False
        if len(coeffs[class_name]) != 8:
            print(f"[ERROR] Class {class_name} coefficients must have 8 elements")
            return False
    
    print(f"[OK] Coefficients valid")
    
    # Check intercepts
    intercepts = params['intercepts']
    if len(intercepts) != 3:
        print(f"[ERROR] Expected 3 intercept values, got {len(intercepts)}")
        return False
    
    for class_name in params['classes']:
        if class_name not in intercepts:
            print(f"[ERROR] Missing intercept for class: {class_name}")
            return False
    
    print(f"[OK] Intercepts valid")
    
    # Print summary
    print("\n" + "="*60)
    print("Model Summary")
    print("="*60)
    print(f"Version: {params['modelVersion']}")
    print(f"Trained: {params['trainedDate']}")
    print(f"Accuracy: {params['accuracy']*100:.2f}%")
    print(f"Features: {params['featureCount']}")
    print(f"Classes: {', '.join(params['classes'])}")
    
    print("\n[OK] All checks passed! Model is ready for deployment.")
    print(f"\nNext step: Copy {json_file} to src/main/resources/")
    
    return True

if __name__ == "__main__":
    json_file = sys.argv[1] if len(sys.argv) > 1 else 'ml-model-params.json'
    success = verify_model(json_file)
    sys.exit(0 if success else 1)


