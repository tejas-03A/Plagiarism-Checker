package com.example.plagiarismchecker.service.nlp.impl;

import com.example.plagiarismchecker.service.nlp.NLPService;
import com.example.plagiarismchecker.service.nlp.model.TextAnalysisResult;
import com.example.plagiarismchecker.service.nlp.model.SimilarityScore;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class NLPServiceImpl implements NLPService {

    private final SentenceDetectorME sentenceDetector;
    private final TokenizerME tokenizer;
    private final POSTaggerME posTagger;

    public NLPServiceImpl() throws Exception {
        // Load NLP models (you can train your own or use pre-trained)
        this.sentenceDetector = loadSentenceDetector();
        this.tokenizer = loadTokenizer();
        this.posTagger = loadPOSTagger();
    }

    @Override
    public TextAnalysisResult analyzeText(String text) {
        TextAnalysisResult result = new TextAnalysisResult();
        
        result.setWordCount(countWords(text));
        result.setSentenceCount(countSentences(text));
        result.setUniqueWords(extractUniqueWords(text));
        result.setAverageWordLength(calculateAverageWordLength(text));
        result.setReadabilityScore(calculateReadability(text));
        result.setKeyPhrases(extractKeyPhrases(text));
        result.setWritingStyle(analyzeWritingStyle(text));
        
        return result;
    }

    @Override
    public SimilarityScore calculateSimilarity(String text1, String text2) {
        SimilarityScore score = new SimilarityScore();
        
        score.setCosineSimilarity(calculateCosineSimilarity(text1, text2));
        score.setJaccardSimilarity(calculateJaccardSimilarity(text1, text2));
        score.setSemanticSimilarity(calculateSemanticSimilarity(text1, text2));
        score.setOverallScore(calculateOverallSimilarity(score));
        
        return score;
    }

    @Override
    public double detectPlagiarismProbability(String text) {
        // Advanced plagiarism detection using multiple features
        double[] features = extractPlagiarismFeatures(text);
        return calculatePlagiarismProbability(features);
    }

    @Override
    public TextAnalysisResult extractKeyFeatures(String text) {
        return analyzeText(text);
    }

    // Helper methods
    private double calculateCosineSimilarity(String text1, String text2) {
        Map<String, Integer> vec1 = createTermFrequencyVector(text1);
        Map<String, Integer> vec2 = createTermFrequencyVector(text2);
        
        Set<String> allTerms = new HashSet<>();
        allTerms.addAll(vec1.keySet());
        allTerms.addAll(vec2.keySet());
        
        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;
        
        for (String term : allTerms) {
            int freq1 = vec1.getOrDefault(term, 0);
            int freq2 = vec2.getOrDefault(term, 0);
            
            dotProduct += freq1 * freq2;
            norm1 += freq1 * freq1;
            norm2 += freq2 * freq2;
        }
        
        return norm1 == 0 || norm2 == 0 ? 0 : dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    private Map<String, Integer> createTermFrequencyVector(String text) {
        return Arrays.stream(text.toLowerCase().split("\\s+"))
                .filter(word -> word.length() > 2)
                .collect(Collectors.toMap(
                        word -> word,
                        word -> 1,
                        Integer::sum
                ));
    }

    private double calculateJaccardSimilarity(String text1, String text2) {
        Set<String> set1 = new HashSet<>(Arrays.asList(text1.toLowerCase().split("\\s+")));
        Set<String> set2 = new HashSet<>(Arrays.asList(text2.toLowerCase().split("\\s+")));
        
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
    }

    private double calculateSemanticSimilarity(String text1, String text2) {
        // Placeholder for advanced semantic analysis
        // Could integrate with Word2Vec, BERT, or other semantic models
        return (calculateCosineSimilarity(text1, text2) + calculateJaccardSimilarity(text1, text2)) / 2;
    }

    private double calculateOverallSimilarity(SimilarityScore score) {
        return (score.getCosineSimilarity() * 0.4 + 
                score.getJaccardSimilarity() * 0.3 + 
                score.getSemanticSimilarity() * 0.3);
    }

    private int countWords(String text) {
        return text.split("\\s+").length;
    }

    private int countSentences(String text) {
        return sentenceDetector.sentDetect(text).length;
    }

    private Set<String> extractUniqueWords(String text) {
        return Arrays.stream(text.toLowerCase().split("\\s+"))
                .filter(word -> word.length() > 2)
                .collect(Collectors.toSet());
    }

    private double calculateAverageWordLength(String text) {
        String[] words = text.split("\\s+");
        return Arrays.stream(words)
                .mapToInt(String::length)
                .average()
                .orElse(0);
    }

    private double calculateReadability(String text) {
        // Flesch Reading Ease simplified
        int words = countWords(text);
        int sentences = countSentences(text);
        int syllables = countSyllables(text);
        
        return words == 0 || sentences == 0 ? 0 : 
               206.835 - 1.015 * (words / sentences) - 84.6 * (syllables / words);
    }

    private int countSyllables(String text) {
        // Simplified syllable count
        return text.toLowerCase().split("[aeiouy]+").length;
    }

    private List<String> extractKeyPhrases(String text) {
        // Extract nouns and adjectives as key phrases
        String[] tokens = tokenizer.tokenize(text);
        String[] tags = posTagger.tag(tokens);
        
        List<String> keyPhrases = new ArrayList<>();
        StringBuilder currentPhrase = new StringBuilder();
        
        for (int i = 0; i < tokens.length; i++) {
            if (tags[i].startsWith("NN") || tags[i].startsWith("JJ")) {
                currentPhrase.append(tokens[i]).append(" ");
            } else if (currentPhrase.length() > 0) {
                keyPhrases.add(currentPhrase.toString().trim());
                currentPhrase = new StringBuilder();
            }
        }
        
        return keyPhrases.stream()
                .filter(phrase -> phrase.split(" ").length >= 2)
                .collect(Collectors.toList());
    }

    private String analyzeWritingStyle(String text) {
        double avgSentenceLength = (double) countWords(text) / countSentences(text);
        double avgWordLength = calculateAverageWordLength(text);
        
        if (avgSentenceLength > 20 && avgWordLength > 5) return "Academic";
        if (avgSentenceLength < 15 && avgWordLength < 5) return "Casual";
        return "Neutral";
    }

    private double[] extractPlagiarismFeatures(String text) {
        return new double[]{
            calculateLexicalDiversity(text),
            calculateAverageSentenceLength(text),
            countPassiveConstructions(text)
        };
    }

    private double calculatePlagiarismProbability(double[] features) {
        // Simple heuristic - can be replaced with ML model
        double score = features[0] * 0.4 + features[1] * 0.3 + features[2] * 0.3;
        return Math.min(score * 100, 100);
    }

    private double calculateLexicalDiversity(String text) {
        Set<String> uniqueWords = extractUniqueWords(text);
        int totalWords = countWords(text);
        return totalWords == 0 ? 0 : (double) uniqueWords.size() / totalWords;
    }

    private double calculateAverageSentenceLength(String text) {
        int sentences = countSentences(text);
        return sentences == 0 ? 0 : (double) countWords(text) / sentences;
    }

    private int countPassiveConstructions(String text) {
        // Simplified passive voice detection
        Pattern passivePattern = Pattern.compile("\\b(am|is|are|was|were|be|been|being)\\s+[a-zA-Z]+ed\\b", Pattern.CASE_INSENSITIVE);
        return (int) passivePattern.matcher(text).results().count();
    }

    private SentenceDetectorME loadSentenceDetector() throws Exception {
        try (InputStream modelIn = new ClassPathResource("nlp-models/en-sent.bin").getInputStream()) {
            return new SentenceDetectorME(new SentenceModel(modelIn));
        }
    }

    private TokenizerME loadTokenizer() throws Exception {
        try (InputStream modelIn = new ClassPathResource("nlp-models/en-token.bin").getInputStream()) {
            return new TokenizerME(new TokenizerModel(modelIn));
        }
    }

    private POSTaggerME loadPOSTagger() throws Exception {
        try (InputStream modelIn = new ClassPathResource("nlp-models/en-pos-maxent.bin").getInputStream()) {
            return new POSTaggerME(new POSModel(modelIn));
        }
    }
}