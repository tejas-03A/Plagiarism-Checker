#!/usr/bin/env python3
"""
Dependency installer for Plagiarism Checker ML components
"""

import subprocess
import sys
import os

def install_requirements():
    """Install all required Python packages"""
    requirements_file = os.path.join(os.path.dirname(__file__), 'requirements.txt')
    
    if not os.path.exists(requirements_file):
        print("Error: requirements.txt not found!")
        return False
    
    try:
        print("Installing Python dependencies...")
        result = subprocess.run([
            sys.executable, '-m', 'pip', 'install', 
            '--upgrade', 'pip'
        ], check=True)
        
        result = subprocess.run([
            sys.executable, '-m', 'pip', 'install',
            '-r', requirements_file
        ], check=True)
        
        print("All dependencies installed successfully!")
        return True
        
    except subprocess.CalledProcessError as e:
        print(f"Error installing dependencies: {e}")
        return False
    except Exception as e:
        print(f"Unexpected error: {e}")
        return False

def download_nltk_data():
    """Download required NLTK data"""
    try:
        import nltk
        print("Downloading NLTK data...")
        
        nltk_data = [
            'punkt',
            'stopwords',
            'wordnet',
            'averaged_perceptron_tagger',
            'maxent_ne_chunker',
            'words'
        ]
        
        for resource in nltk_data:
            print(f"Downloading {resource}...")
            nltk.download(resource, quiet=False)
            
        print("NLTK data downloaded successfully!")
        return True
        
    except ImportError:
        print("NLTK not installed. Please install requirements first.")
        return False
    except Exception as e:
        print(f"Error downloading NLTK data: {e}")
        return False

def download_spacy_model():
    """Download spaCy model"""
    try:
        print("Downloading spaCy model...")
        result = subprocess.run([
            sys.executable, '-m', 'spacy', 'download', 'en_core_web_sm'
        ], check=True)
        print("spaCy model downloaded successfully!")
        return True
        
    except subprocess.CalledProcessError:
        print("spaCy model download failed. You can skip this if not using spaCy.")
        return False
    except Exception as e:
        print(f"Error downloading spaCy model: {e}")
        return False

def main():
    """Main installation function"""
    print("=" * 50)
    print("Plagiarism Checker - Dependency Installer")
    print("=" * 50)
    
    # Install Python packages
    if not install_requirements():
        sys.exit(1)
    
    # Download NLTK data
    if not download_nltk_data():
        print("Warning: NLTK data download failed. Some features may not work.")
    
    # Download spaCy model (optional)
    try:
        download_spacy_model()
    except:
        print("spaCy model installation skipped (optional)")
    
    print("\n" + "=" * 50)
    print("Installation completed!")
    print("You can now run: python train_model.py")
    print("=" * 50)

if __name__ == "__main__":
    main()