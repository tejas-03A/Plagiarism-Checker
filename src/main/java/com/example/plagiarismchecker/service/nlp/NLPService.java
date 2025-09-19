package com.example.plagiarismchecker.service.nlp;

import com.example.plagiarismchecker.service.nlp.model.TextAnalysisResult;
import com.example.plagiarismchecker.service.nlp.model.SimilarityScore;

public interface NLPService {
    TextAnalysisResult analyzeText(String text);
    SimilarityScore calculateSimilarity(String text1, String text2);
    double detectPlagiarismProbability(String text);
    TextAnalysisResult extractKeyFeatures(String text);
}