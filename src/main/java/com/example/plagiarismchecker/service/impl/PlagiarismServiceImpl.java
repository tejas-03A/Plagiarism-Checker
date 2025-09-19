package com.example.plagiarismchecker.service.impl;

import com.example.plagiarismchecker.model.PlagiarismResult;
import com.example.plagiarismchecker.model.TextAnalysisResult;
import com.example.plagiarismchecker.service.PlagiarismService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class PlagiarismServiceImpl implements PlagiarismService {

    // Common academic phrases that might indicate plagiarism
    private static final Set<String> COMMON_ACADEMIC_PHRASES = Set.of(
        "it is important to note", "in conclusion", "research has shown",
        "studies indicate", "according to", "as a result", "in other words",
        "this suggests that", "it can be seen that", "the results show",
        "previous research has", "literature review shows", "findings indicate",
        "data analysis reveals", "statistical analysis shows", "it is evident that",
        "research demonstrates", "empirical evidence suggests", "the data indicates",
        "analysis reveals that", "it has been established", "scholars have argued",
        "the literature suggests", "research findings show", "it is widely accepted"
    );

    @Override
    public PlagiarismResult checkPlagiarism(String text) {
        TextAnalysisResult analysis = analyzeText(text);
        double plagiarismScore = calculatePlagiarismProbability(text, analysis);
        String riskLevel = determineRiskLevel(plagiarismScore);
        
        PlagiarismResult result = new PlagiarismResult();
        result.setPlagiarismProbability(plagiarismScore);
        result.setRiskLevel(riskLevel);
        result.setTextAnalysisResult(analysis);
        result.setContentPreview(generatePreview(text));
        result.setKeyFindings(generateFindings(plagiarismScore, analysis));
        
        return result;
    }

    @Override
    public PlagiarismResult analyzeSingleDocument(MultipartFile file) throws IOException {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        PlagiarismResult result = checkPlagiarism(content);
        result.setFileName(file.getOriginalFilename());
        return result;
    }

    @Override
    public List<PlagiarismResult> compareDocuments(MultipartFile[] files) throws IOException {
        List<PlagiarismResult> results = new ArrayList<>();
        
        // Analyze each document individually
        for (MultipartFile file : files) {
            PlagiarismResult result = analyzeSingleDocument(file);
            results.add(result);
        }
        
        // Calculate similarity scores between documents
        calculateSimilarityScores(results);
        
        return results;
    }

    private void calculateSimilarityScores(List<PlagiarismResult> results) {
        for (int i = 0; i < results.size(); i++) {
            PlagiarismResult result1 = results.get(i);
            List<String> comparisons = new ArrayList<>();
            
            for (int j = 0; j < results.size(); j++) {
                if (i != j) {
                    PlagiarismResult result2 = results.get(j);
                    double similarity = calculateDocumentSimilarity(
                        result1.getTextAnalysisResult(), 
                        result2.getTextAnalysisResult()
                    );
                    String similarityLevel = getSimilarityLevel(similarity);
                    comparisons.add(String.format("%s: %.2f%% similar (%s)", 
                        result2.getFileName(), similarity, similarityLevel));
                }
            }
            
            result1.setComparisonResults(comparisons);
        }
    }

    private String getSimilarityLevel(double similarity) {
        if (similarity > 70) return "Very High";
        if (similarity > 50) return "High";
        if (similarity > 30) return "Moderate";
        if (similarity > 15) return "Low";
        return "Very Low";
    }

    private double calculateDocumentSimilarity(TextAnalysisResult analysis1, TextAnalysisResult analysis2) {
        if (analysis1 == null || analysis2 == null || 
            analysis1.getUniqueWords() == null || analysis2.getUniqueWords() == null) {
            return 0.0;
        }
        
        Set<String> words1 = analysis1.getUniqueWords();
        Set<String> words2 = analysis2.getUniqueWords();
        
        if (words1.isEmpty() || words2.isEmpty()) {
            return 0.0;
        }
        
        // Jaccard similarity for word overlap
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        double jaccardSimilarity = union.isEmpty() ? 0.0 : 
            (double) intersection.size() / union.size();
        
        // Additional similarity metrics
        double lengthSimilarity = 1.0 - Math.abs(analysis1.getWordCount() - analysis2.getWordCount()) / 
            (double) Math.max(analysis1.getWordCount(), analysis2.getWordCount());
        
        double lexicalSimilarity = 1.0 - Math.abs(
            (analysis1.getLexicalDiversity() != null ? analysis1.getLexicalDiversity() : 0) - 
            (analysis2.getLexicalDiversity() != null ? analysis2.getLexicalDiversity() : 0)
        );
        
        // Weighted average of different similarity measures
        double overallSimilarity = (jaccardSimilarity * 0.6) + 
                                  (lengthSimilarity * 0.2) + 
                                  (lexicalSimilarity * 0.2);
        
        return overallSimilarity * 100;
    }

    private TextAnalysisResult analyzeText(String text) {
        TextAnalysisResult analysis = new TextAnalysisResult();
        
        // Word count
        String[] words = text.split("\\s+");
        analysis.setWordCount(words.length);
        
        // Sentence count (improved approximation)
        String[] sentences = text.split("[.!?]+\\s+");
        analysis.setSentenceCount(sentences.length);
        
        // Average word length
        double totalLength = 0;
        for (String word : words) {
            totalLength += word.replaceAll("[^a-zA-Z]", "").length(); // Only count letters
        }
        analysis.setAverageWordLength(words.length > 0 ? totalLength / words.length : 0);
        
        // Unique words (case insensitive)
        Set<String> uniqueWords = new HashSet<>();
        for (String word : words) {
            String cleanWord = word.toLowerCase().replaceAll("[^a-z]", "");
            if (cleanWord.length() > 2) { // Ignore very short words
                uniqueWords.add(cleanWord);
            }
        }
        analysis.setUniqueWords(uniqueWords);
        
        // Lexical diversity
        analysis.setLexicalDiversity(words.length > 0 ? (double) uniqueWords.size() / words.length : 0);
        
        // Readability score (improved Flesch reading ease approximation)
        analysis.setReadabilityScore(calculateReadability(words.length, sentences.length, totalLength));
        
        // Writing style
        analysis.setWritingStyle(determineWritingStyle(words));
        
        return analysis;
    }

    private double calculatePlagiarismProbability(String text, TextAnalysisResult analysis) {
        String cleanText = preprocessText(text);
        double totalScore = 0.0;
        
        // 1. Check for common academic phrases (20% weight)
        double phraseScore = checkForCommonPhrases(cleanText) * 0.2;
        
        // 2. Check text length (10% weight)
        double lengthScore = checkTextLength(text.length()) * 0.1;
        
        // 3. Check for repetition (20% weight)
        double repetitionScore = checkForRepetition(cleanText) * 0.2;
        
        // 4. Check lexical diversity (20% weight)
        double lexicalScore = checkLexicalDiversity(analysis.getLexicalDiversity()) * 0.2;
        
        // 5. Check sentence structure similarity (15% weight)
        double structureScore = checkSentenceStructure(cleanText) * 0.15;
        
        // 6. Check word frequency patterns (15% weight)
        double frequencyScore = checkWordFrequency(cleanText) * 0.15;
        
        totalScore = phraseScore + lengthScore + repetitionScore + 
                    lexicalScore + structureScore + frequencyScore;
        
        return Math.min(Math.max(totalScore, 0.0), 100.0);
    }

    private String preprocessText(String text) {
        return text.toLowerCase()
                  .replaceAll("[^a-zA-Z0-9\\s]", "") // Remove punctuation
                  .replaceAll("\\s+", " ")           // Normalize whitespace
                  .trim();
    }

    private double checkForCommonPhrases(String text) {
        int foundPhrases = 0;
        for (String phrase : COMMON_ACADEMIC_PHRASES) {
            if (text.contains(phrase.toLowerCase())) {
                foundPhrases++;
            }
        }
        
        // More than 5 common phrases is suspicious
        return Math.min(foundPhrases * 15, 100);
    }

    private double checkTextLength(int length) {
        // Very short texts (less than 100 chars) are more suspicious
        if (length < 100) return 30.0;
        if (length < 200) return 15.0;
        return 0.0;
    }

    private double checkForRepetition(String text) {
        String[] words = text.split("\\s+");
        Map<String, Integer> wordFrequency = new HashMap<>();
        
        for (String word : words) {
            if (word.length() > 4) { // Only consider words longer than 4 characters
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
        }
        
        double repetitionScore = 0;
        for (int count : wordFrequency.values()) {
            if (count > 8) { // Words repeated more than 8 times
                repetitionScore += (count - 8) * 3;
            } else if (count > 5) { // Words repeated more than 5 times
                repetitionScore += (count - 5) * 2;
            }
        }
        
        return Math.min(repetitionScore, 50.0);
    }

    private double checkLexicalDiversity(Double lexicalDiversity) {
        if (lexicalDiversity == null) return 0.0;
        
        // Low lexical diversity (below 0.4) suggests possible plagiarism
        if (lexicalDiversity < 0.3) return 40.0;
        if (lexicalDiversity < 0.4) return 25.0;
        if (lexicalDiversity < 0.5) return 10.0;
        return 0.0;
    }

    private double checkSentenceStructure(String text) {
        String[] sentences = text.split("[.!?]+\\s+");
        if (sentences.length < 2) return 0.0;
        
        // Check if sentences start with similar patterns
        Map<String, Integer> sentenceStartPatterns = new HashMap<>();
        for (String sentence : sentences) {
            String[] words = sentence.trim().split("\\s+");
            if (words.length > 3) {
                String startPattern = words[0] + " " + words[1] + " " + words[2];
                sentenceStartPatterns.put(startPattern, 
                    sentenceStartPatterns.getOrDefault(startPattern, 0) + 1);
            }
        }
        
        double structureScore = 0;
        for (int count : sentenceStartPatterns.values()) {
            if (count > 2) {
                structureScore += (count - 2) * 10;
            }
        }
        
        return Math.min(structureScore, 30.0);
    }

    private double checkWordFrequency(String text) {
        String[] words = text.split("\\s+");
        Map<String, Integer> frequency = new HashMap<>();
        
        for (String word : words) {
            if (word.length() > 3) {
                frequency.put(word, frequency.getOrDefault(word, 0) + 1);
            }
        }
        
        // Calculate frequency distribution score
        double score = 0;
        int totalWords = words.length;
        for (int count : frequency.values()) {
            double frequencyRatio = (double) count / totalWords;
            if (frequencyRatio > 0.05) { // Words appearing more than 5% of total text
                score += frequencyRatio * 200;
            }
        }
        
        return Math.min(score, 25.0);
    }

    private String determineRiskLevel(double score) {
        if (score > 70) return "🔴 High Risk";
        if (score > 40) return "🟡 Medium Risk";
        return "🟢 Low Risk";
    }

    private String generatePreview(String text) {
        return text.length() > 150 ? text.substring(0, 150) + "..." : text;
    }

    private List<String> generateFindings(double score, TextAnalysisResult analysis) {
        List<String> findings = new ArrayList<>();
        
        if (score > 70) {
            findings.add("🔴 High probability of plagiarism detected (" + String.format("%.1f", score) + "%)");
            findings.add("• Multiple common academic phrases found");
            findings.add("• Significant text repetition detected");
        } else if (score > 40) {
            findings.add("🟡 Moderate plagiarism risk detected (" + String.format("%.1f", score) + "%)");
            findings.add("• Some common academic phrases identified");
            findings.add("• Consider reviewing and citing sources properly");
        } else {
            findings.add("🟢 Low plagiarism risk detected (" + String.format("%.1f", score) + "%)");
            findings.add("• Content appears to be original");
            findings.add("• Good writing diversity");
        }
        
        if (analysis.getLexicalDiversity() < 0.4) {
            findings.add("• Low lexical diversity suggests possible copying");
        }
        
        if (analysis.getWordCount() < 150) {
            findings.add("• Short text length increases plagiarism risk");
        }
        
        // Add specific metrics
        findings.add("• Word count: " + analysis.getWordCount());
        findings.add("• Sentence count: " + analysis.getSentenceCount());
        findings.add("• Lexical diversity: " + String.format("%.2f", analysis.getLexicalDiversity()));
        findings.add("• Unique words: " + (analysis.getUniqueWords() != null ? analysis.getUniqueWords().size() : 0));
        findings.add("• Writing style: " + analysis.getWritingStyle());
        findings.add("• Readability score: " + String.format("%.1f", analysis.getReadabilityScore()));
        
        return findings;
    }

    private double calculateReadability(int wordCount, int sentenceCount, double totalLength) {
        if (sentenceCount == 0 || wordCount == 0) return 0;
        
        double wordsPerSentence = (double) wordCount / sentenceCount;
        double syllablesPerWord = totalLength / wordCount * 0.4; // Improved approximation
        
        // Flesch Reading Ease formula approximation
        double readability = 206.835 - (1.015 * wordsPerSentence) - (84.6 * syllablesPerWord);
        
        return Math.max(0, Math.min(100, readability));
    }

    private String determineWritingStyle(String[] words) {
        if (words.length == 0) return "Unknown";
        
        int complexWords = 0;
        int longSentences = 0;
        
        for (String word : words) {
            if (word.length() > 6) complexWords++;
        }
        
        double complexity = (double) complexWords / words.length;
        
        if (complexity > 0.25) return "Academic";
        if (complexity > 0.12) return "Formal";
        return "Casual";
    }
}