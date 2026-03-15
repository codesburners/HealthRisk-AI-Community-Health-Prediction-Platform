"""
Train Random Forest model for health risk prediction.
Uses Grid Search CV for hyperparameter optimization and
Mutual Information for feature selection analysis.
Exports trained model parameters (decision trees) to JSON format.
"""
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import cross_val_score, train_test_split, GridSearchCV
from sklearn.metrics import classification_report, confusion_matrix
from sklearn.feature_selection import mutual_info_classif
import json
from datetime import datetime
import os

FEATURE_NAMES = [
    'total_cases', 'case_rate', 'avg_aqi', 'avg_temperature',
    'avg_humidity', 'avg_stress', 'avg_body_temp', 'population_density'
]
CLASS_NAMES = ['LOW', 'MEDIUM', 'HIGH']


def load_training_data(csv_file='training_data.csv'):
    """Load training data from CSV file."""
    if not os.path.exists(csv_file):
        print(f"Error: {csv_file} not found!")
        print("Please run 'python scripts/generate_training_data.py' first")
        return None
    df = pd.read_csv(csv_file)
    print(f"Loaded {len(df)} training records from {csv_file}")
    return df


def feature_selection_analysis(X, y, feature_names):
    """
    Optimization Concept: Feature Selection via Mutual Information.
    Quantifies the dependency between each feature and the target label.
    Higher MI = feature carries more predictive information.
    """
    print("\n" + "=" * 60)
    print("Feature Selection Optimization (Mutual Information)")
    print("=" * 60)

    mi_scores = mutual_info_classif(X, y, random_state=42)

    # Sort by importance
    mi_ranking = sorted(zip(feature_names, mi_scores), key=lambda x: x[1], reverse=True)

    print(f"\n{'Feature':<25} {'MI Score':<12} {'Rank'}")
    print("-" * 45)
    for rank, (feat, score) in enumerate(mi_ranking, 1):
        bar = "#" * int(score * 40)
        print(f"  {feat:<23} {score:<12.4f} #{rank}  {bar}")

    # Identify weak features (MI < 0.05)
    weak = [f for f, s in mi_ranking if s < 0.05]
    if weak:
        print(f"\n[!]  Low-information features: {weak}")
        print("    (Kept for model robustness, but could be removed)")
    else:
        print("\n[OK] All features carry significant predictive information")

    return mi_scores


def preprocess_data(df):
    """Extract and preprocess features."""
    missing = [f for f in FEATURE_NAMES if f not in df.columns]
    if missing:
        print(f"Error: Missing features: {missing}")
        return None, None, None, None, None

    X = df[FEATURE_NAMES].values

    # Handle missing values
    defaults = {
        'total_cases': 0, 'case_rate': 0, 'avg_aqi': 50,
        'avg_temperature': 25, 'avg_humidity': 50, 'avg_stress': 0,
        'avg_body_temp': 37.0, 'population_density': 100
    }
    X = pd.DataFrame(X, columns=FEATURE_NAMES).fillna(defaults).values

    y = df['risk_level'].map({'LOW': 0, 'MEDIUM': 1, 'HIGH': 2}).values

    # Normalization parameters (min-max)
    feature_min = X.min(axis=0)
    feature_max = X.max(axis=0)

    print("\nFeature ranges:")
    for i, feat in enumerate(FEATURE_NAMES):
        print(f"  {feat:20s} [{feature_min[i]:8.2f}, {feature_max[i]:8.2f}]")

    # Normalize
    X_normalized = (X - feature_min) / (feature_max - feature_min + 1e-10)
    X_normalized = np.clip(X_normalized, 0, 1)

    return X_normalized, y, feature_min, feature_max


def hyperparameter_optimization(X_train, y_train):
    """
    Optimization Concept: Grid Search with Cross-Validation.
    Exhaustively searches the hyperparameter space to find the combination
    that minimizes cross-validation error (maximizes accuracy).
    """
    print("\n" + "=" * 60)
    print("Hyperparameter Optimization (Grid Search CV)")
    print("=" * 60)

    param_grid = {
        'n_estimators': [50, 100, 200],
        'max_depth': [5, 10, 15],
        'min_samples_split': [2, 5, 10],
        'min_samples_leaf': [1, 2, 4]
    }

    total_combos = 1
    for v in param_grid.values():
        total_combos *= len(v)
    print(f"\nSearching {total_combos} parameter combinations x 5 folds = {total_combos * 5} fits...")

    grid_search = GridSearchCV(
        RandomForestClassifier(random_state=42, oob_score=True),
        param_grid,
        cv=5,
        scoring='accuracy',
        n_jobs=-1,
        verbose=0,
        return_train_score=True
    )

    grid_search.fit(X_train, y_train)

    print(f"\n[OK] Best Parameters Found:")
    for param, value in grid_search.best_params_.items():
        print(f"   {param}: {value}")
    print(f"\n[OK] Best CV Accuracy: {grid_search.best_score_:.4f} ({grid_search.best_score_ * 100:.2f}%)")

    # Show top 5 parameter combinations
    results = pd.DataFrame(grid_search.cv_results_)
    results = results.sort_values('rank_test_score').head(5)
    print(f"\n   Top 5 Configurations:")
    print(f"   {'Rank':<6} {'Mean Accuracy':<16} {'Std':<10} {'Params'}")
    for _, row in results.iterrows():
        print(f"   #{int(row['rank_test_score']):<5} {row['mean_test_score']:<16.4f} "
              f"±{row['std_test_score']:<9.4f} {row['params']}")

    return grid_search.best_estimator_, grid_search.best_params_


def train_and_evaluate(model, X_train, X_test, y_train, y_test):
    """Evaluate the optimized model."""
    print("\n" + "=" * 60)
    print("Model Evaluation")
    print("=" * 60)

    train_score = model.score(X_train, y_train)
    test_score = model.score(X_test, y_test)
    cv_scores = cross_val_score(model, X_train, y_train, cv=5)

    print(f"\n[OK] Training Accuracy:     {train_score:.4f} ({train_score * 100:.2f}%)")
    print(f"[OK] Test Accuracy:         {test_score:.4f} ({test_score * 100:.2f}%)")
    print(f"[OK] Cross-Validation:      {cv_scores.mean():.4f} (±{cv_scores.std() * 2:.4f})")

    if hasattr(model, 'oob_score_'):
        print(f"[OK] OOB Score:             {model.oob_score_:.4f} ({model.oob_score_ * 100:.2f}%)")

    # Feature importance
    print("\n" + "=" * 60)
    print("Feature Importance (from Random Forest)")
    print("=" * 60)
    importances = model.feature_importances_
    sorted_idx = np.argsort(importances)[::-1]
    for rank, idx in enumerate(sorted_idx, 1):
        bar = "#" * int(importances[idx] * 50)
        print(f"  #{rank} {FEATURE_NAMES[idx]:<23} {importances[idx]:.4f}  {bar}")

    # Classification report
    y_pred = model.predict(X_test)
    print("\n" + "=" * 60)
    print("Classification Report")
    print("=" * 60)
    print(classification_report(y_test, y_pred, target_names=CLASS_NAMES))

    cm = confusion_matrix(y_test, y_pred)
    print("Confusion Matrix:")
    print(f"         Predicted")
    print(f"         {'LOW':>6} {'MEDIUM':>7} {'HIGH':>6}")
    for i, cls in enumerate(CLASS_NAMES):
        print(f"  {cls:<7} {cm[i][0]:5d}  {cm[i][1]:6d}  {cm[i][2]:5d}")

    return test_score


def export_tree(tree, feature_count):
    """Recursively export a single decision tree to JSON-serializable dict."""
    tree_ = tree.tree_

    def recurse(node_id):
        if tree_.feature[node_id] == -2:  # Leaf node
            # value shape: (n_nodes, n_classes, 1) -> get class distribution
            class_counts = tree_.value[node_id][0].tolist()
            total = sum(class_counts)
            probs = [c / total if total > 0 else 0 for c in class_counts]
            return {"leaf": True, "value": probs}
        else:
            return {
                "leaf": False,
                "feature": int(tree_.feature[node_id]),
                "threshold": round(float(tree_.threshold[node_id]), 6),
                "left": recurse(tree_.children_left[node_id]),
                "right": recurse(tree_.children_right[node_id])
            }

    return recurse(0)


def export_model(model, feature_min, feature_max, accuracy, best_params,
                 mi_scores, output_file='ml-model-params.json'):
    """Export Random Forest model to JSON format for Java inference."""
    print(f"\nExporting model with {len(model.estimators_)} trees...")

    trees_json = []
    for i, estimator in enumerate(model.estimators_):
        tree_data = export_tree(estimator, len(FEATURE_NAMES))
        trees_json.append(tree_data)

    model_params = {
        "modelType": "RANDOM_FOREST",
        "modelVersion": "2.0",
        "trainedDate": datetime.now().strftime("%Y-%m-%d"),
        "accuracy": float(accuracy),
        "featureCount": len(FEATURE_NAMES),
        "classCount": len(CLASS_NAMES),
        "classes": CLASS_NAMES,
        "featureNames": FEATURE_NAMES,
        "normalization": {
            "min": feature_min.tolist(),
            "max": feature_max.tolist()
        },
        "featureImportance": model.feature_importances_.tolist(),
        "mutualInformation": mi_scores.tolist(),
        "bestHyperparameters": best_params,
        "treeCount": len(trees_json),
        "trees": trees_json
    }

    with open(output_file, 'w') as f:
        json.dump(model_params, f, indent=2)

    file_size_kb = os.path.getsize(output_file) / 1024
    print(f"\n[OK] Model exported to {output_file}")
    print(f"   File size: {file_size_kb:.1f} KB")
    print(f"   Trees: {len(trees_json)}")
    print(f"   Accuracy: {accuracy * 100:.2f}%")

    return model_params


def main():
    print("=" * 60)
    print("ML Model Training — Random Forest with Optimization")
    print("=" * 60)

    # Load data
    df = load_training_data()
    if df is None:
        return

    # Preprocess
    result = preprocess_data(df)
    if result[0] is None:
        return
    X, y, feature_min, feature_max = result

    # Optimization 1: Feature Selection (Mutual Information)
    mi_scores = feature_selection_analysis(X, y, FEATURE_NAMES)

    # Split data
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.2, random_state=42, stratify=y
    )
    print(f"\nTraining set: {len(X_train)} samples")
    print(f"Test set:     {len(X_test)} samples")

    # Optimization 2: Hyperparameter Optimization (Grid Search CV)
    model, best_params = hyperparameter_optimization(X_train, y_train)

    # Evaluate
    accuracy = train_and_evaluate(model, X_train, X_test, y_train, y_test)

    # Export
    export_model(model, feature_min, feature_max, accuracy, best_params,
                 mi_scores)

    # Also copy to resources
    resources_dir = 'src/main/resources'
    if os.path.exists(resources_dir):
        import shutil
        shutil.copy('ml-model-params.json', os.path.join(resources_dir, 'ml-model-params.json'))
        print(f"[OK] Copied to {resources_dir}/ml-model-params.json")

    print("\n" + "=" * 60)
    print("Training Complete!")
    print("=" * 60)
    print(f"\nOptimizations Applied:")
    print(f"  1. Mutual Information Feature Selection")
    print(f"  2. Grid Search CV Hyperparameter Optimization")
    print(f"  3. Random Forest Ensemble (Bagging Optimization)")
    print(f"\nNext: Restart Spring Boot -> logs will show 'ML model loaded'")


if __name__ == "__main__":
    main()
