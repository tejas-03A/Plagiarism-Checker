import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.ensemble import RandomForestClassifier
from sklearn.svm import SVC
from sklearn.naive_bayes import MultinomialNB
from sklearn.model_selection import train_test_split, cross_val_score
from sklearn.metrics import classification_report, accuracy_score
import joblib
import os
import re
import nltk
from nltk.corpus import stopwords
from nltk.tokenize import word_tokenize
from nltk.stem import PorterStemmer
import matplotlib.pyplot as plt
import seaborn as sns

# Download required NLTK data
nltk.download('punkt')
nltk.download('stopwords')
nltk.download('wordnet')

class AdvancedPlagiarismModelTrainer:
    def __init__(self):
        self.vectorizer = TfidfVectorizer(
            max_features=10000,
            ngram_range=(1, 3),
            stop_words='english',
            min_df=2,
            max_df=0.8
        )
        self.models = {
            'random_forest': RandomForestClassifier(n_estimators=200, random_state=42, n_jobs=-1),
            'svm': SVC(kernel='linear', probability=True, random_state=42),
            'naive_bayes': MultinomialNB()
        }
        self.best_model = None
        self.stemmer = PorterStemmer()
        
    def advanced_preprocess_text(self, text):
        """Advanced text preprocessing"""
        if not isinstance(text, str):
            return ""
            
        # Convert to lowercase
        text = text.lower()
        
        # Remove special characters and digits
        text = re.sub(r'[^a-zA-Z\s]', '', text)
        
        # Tokenize
        tokens = word_tokenize(text)
        
        # Remove stop words and short tokens
        stop_words = set(stopwords.words('english'))
        tokens = [
            self.stemmer.stem(token) 
            for token in tokens 
            if token not in stop_words and len(token) > 2
        ]
        
        return ' '.join(tokens)
    
    def create_comprehensive_training_data(self):
        """Create comprehensive training data with various plagiarism patterns"""
        # Original academic texts
        original_texts = [
            # Academic writing samples
            "Machine learning represents a subset of artificial intelligence that primarily focuses on the development of algorithms capable of learning from and making predictions based on data.",
            "Climate change refers to long-term shifts in global temperatures and weather patterns, primarily caused by human activities such as burning fossil fuels and deforestation.",
            "Renewable energy sources including solar, wind, and hydroelectric power offer sustainable alternatives to traditional fossil fuels, reducing greenhouse gas emissions.",
            "Blockchain technology enables secure, transparent, and decentralized transactions through distributed ledger systems, revolutionizing various industries.",
            "Quantum computing utilizes principles of quantum mechanics to process information in fundamentally different ways than classical computers, offering exponential speedups."
        ]
        
        plagiarized_texts = []
        labels = []
        
        # Generate various types of plagiarism
        for text in original_texts:
            # Original (0 = not plagiarized)
            plagiarized_texts.append(text)
            labels.append(0)
            
            # Type 1: Direct copy (high plagiarism)
            plagiarized_texts.append(text[:len(text)//2] + " and other important aspects.")
            labels.append(1)
            
            # Type 2: Paraphrasing (medium plagiarism)
            paraphrased = text.replace("represents", "is").replace("primarily focuses on", "concentrates mainly on")
            paraphrased = paraphrased.replace("development", "creation").replace("capable of", "able to")
            plagiarized_texts.append(paraphrased)
            labels.append(1)
            
            # Type 3: Synonym replacement (low plagiarism)
            synonyms = {
                "machine": "computer", "learning": "training", "algorithms": "methods",
                "artificial": "synthetic", "intelligence": "understanding",
                "climate": "weather", "change": "shift", "global": "worldwide",
                "renewable": "sustainable", "energy": "power", "sources": "resources"
            }
            synonym_text = text
            for word, syn in synonyms.items():
                synonym_text = synonym_text.replace(word, syn)
            plagiarized_texts.append(synonym_text)
            labels.append(1)
            
            # Type 4: Mixed sources (patchwriting)
            mixed_text = text[:100] + " " + original_texts[(original_texts.index(text) + 1) % len(original_texts)][100:200] + " " + text[200:]
            plagiarized_texts.append(mixed_text)
            labels.append(1)
            
            # Type 5: Light paraphrasing with structure change
            words = text.split()
            if len(words) > 20:
                restructured = " ".join(words[10:] + words[:10])
                plagiarized_texts.append(restructured)
                labels.append(1)
        
        return plagiarized_texts, labels
    
    def extract_features(self, texts):
        """Extract additional features beyond TF-IDF"""
        features = []
        
        for text in texts:
            # Basic text statistics
            words = text.split()
            sentences = nltk.sent_tokenize(text)
            
            feature_vector = [
                len(words),  # Word count
                len(sentences),  # Sentence count
                len(set(words)) / max(len(words), 1),  # Lexical diversity
                np.mean([len(word) for word in words]) if words else 0,  # Avg word length
                np.mean([len(sent) for sent in sentences]) if sentences else 0,  # Avg sentence length
                sum(1 for word in words if word in stopwords.words('english')) / max(len(words), 1)  # Stopword ratio
            ]
            features.append(feature_vector)
        
        return np.array(features)
    
    def train_and_evaluate(self):
        """Train and evaluate multiple models"""
        print("Creating comprehensive training data...")
        texts, labels = self.create_comprehensive_training_data()
        
        print("Preprocessing texts...")
        processed_texts = [self.advanced_preprocess_text(text) for text in texts]
        
        print("Vectorizing texts...")
        X_tfidf = self.vectorizer.fit_transform(processed_texts)
        
        print("Extracting additional features...")
        X_additional = self.extract_features(processed_texts)
        
        # Combine features
        from scipy.sparse import hstack
        X_combined = hstack([X_tfidf, X_additional])
        y = np.array(labels)
        
        print("Splitting data...")
        X_train, X_test, y_train, y_test = train_test_split(
            X_combined, y, test_size=0.2, random_state=42, stratify=y
        )
        
        best_accuracy = 0
        best_model_name = ""
        
        print("\nTraining and evaluating models...")
        for name, model in self.models.items():
            print(f"\nTraining {name}...")
            
            # Cross-validation
            cv_scores = cross_val_score(model, X_train, y_train, cv=5, n_jobs=-1)
            print(f"Cross-validation scores: {cv_scores}")
            print(f"Mean CV accuracy: {cv_scores.mean():.3f} (+/- {cv_scores.std() * 2:.3f})")
            
            # Train on full training set
            model.fit(X_train, y_train)
            
            # Test set evaluation
            y_pred = model.predict(X_test)
            accuracy = accuracy_score(y_test, y_pred)
            print(f"Test accuracy: {accuracy:.3f}")
            
            if accuracy > best_accuracy:
                best_accuracy = accuracy
                best_model_name = name
                self.best_model = model
            
            print(f"Classification report for {name}:")
            print(classification_report(y_test, y_pred, target_names=['Original', 'Plagiarized']))
        
        print(f"\nBest model: {best_model_name} with accuracy {best_accuracy:.3f}")
        
        # Feature importance (for tree-based models)
        if hasattr(self.best_model, 'feature_importances_'):
            print("\nTop feature importances:")
            feature_names = list(self.vectorizer.get_feature_names_out()) + [
                'word_count', 'sentence_count', 'lexical_diversity',
                'avg_word_length', 'avg_sentence_length', 'stopword_ratio'
            ]
            
            importances = self.best_model.feature_importances_
            indices = np.argsort(importances)[::-1][:10]
            
            for i in indices:
                print(f"{feature_names[i]}: {importances[i]:.4f}")
        
        return best_accuracy
    
    def save_model(self, model_path):
        """Save the trained model and vectorizer"""
        os.makedirs(os.path.dirname(model_path), exist_ok=True)
        
        model_data = {
            'vectorizer': self.vectorizer,
            'model': self.best_model,
            'model_name': [name for name, model in self.models.items() if model == self.best_model][0],
            'metadata': {
                'training_date': pd.Timestamp.now(),
                'feature_names': list(self.vectorizer.get_feature_names_out()) + [
                    'word_count', 'sentence_count', 'lexical_diversity',
                    'avg_word_length', 'avg_sentence_length', 'stopword_ratio'
                ]
            }
        }
        
        joblib.dump(model_data, model_path)
        print(f"Model saved to {model_path}")
    
    def load_model(self, model_path):
        """Load a trained model"""
        model_data = joblib.load(model_path)
        self.vectorizer = model_data['vectorizer']
        self.best_model = model_data['model']
        print(f"Model loaded from {model_path}")
        print(f"Model type: {model_data['model_name']}")
        print(f"Training date: {model_data['metadata']['training_date']}")
    
    def predict_plagiarism(self, text):
        """Predict plagiarism probability for new text"""
        if self.best_model is None:
            raise ValueError("Model not trained or loaded")
        
        processed_text = self.advanced_preprocess_text(text)
        X_tfidf = self.vectorizer.transform([processed_text])
        X_additional = self.extract_features([processed_text])
        
        from scipy.sparse import hstack
        X_combined = hstack([X_tfidf, X_additional])
        
        probability = self.best_model.predict_proba(X_combined)[0][1]
        return probability

# Main execution
if __name__ == "__main__":
    print("=== Advanced Plagiarism Detection Model Training ===")
    
    trainer = AdvancedPlagiarismModelTrainer()
    
    # Train the model
    accuracy = trainer.train_and_evaluate()
    
    # Save the model
    model_path = "../data/models/advanced-plagiarism-model.joblib"
    trainer.save_model(model_path)
    
    # Test with sample texts
    print("\n=== Testing with Sample Texts ===")
    
    test_texts = [
        "Machine learning is a subset of artificial intelligence that focuses on algorithms.",
        "Computer training represents a part of synthetic understanding that concentrates on methods.",
        "This is some completely original text about weather patterns and climate shifts."
    ]
    
    for i, text in enumerate(test_texts):
        probability = trainer.predict_plagiarism(text)
        print(f"Text {i+1}: {probability:.3f} plagiarism probability")
        print(f"Preview: {text[:100]}...")
        print()
    
    print("Training completed successfully!")