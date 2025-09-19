package com.example.plagiarismchecker.service.nlp.model;

import java.util.List;
import java.util.Set;

public class TextAnalysisResult {
    private int wordCount;
    private int sentenceCount;
    private Set<String> uniqueWords;
    private double averageWordLength;
    private double readabilityScore;
    private List<String> keyPhrases;
    private String writingStyle;
    private double lexicalDiversity;
    private double averageSentenceLength;

    // Getters and Setters
    public int getWordCount() { return wordCount; }
    public void setWordCount(int wordCount) { this.wordCount = wordCount; }

    public int getSentenceCount() { return sentenceCount; }
    public void setSentenceCount(int sentenceCount) { this.sentenceCount = sentenceCount; }

    public Set<String> getUniqueWords() { return uniqueWords; }
    public void setUniqueWords(Set<String> uniqueWords) { this.uniqueWords = uniqueWords; }

    public double getAverageWordLength() { return averageWordLength; }
    public void setAverageWordLength(double averageWordLength) { this.averageWordLength = averageWordLength; }

    public double getReadabilityScore() { return readabilityScore; }
    public void setReadabilityScore(double readabilityScore) { this.readabilityScore = readabilityScore; }

    public List<String> getKeyPhrases() { return keyPhrases; }
    public void setKeyPhrases(List<String> keyPhrases) { this.keyPhrases = keyPhrases; }

    public String getWritingStyle() { return writingStyle; }
    public void setWritingStyle(String writingStyle) { this.writingStyle = writingStyle; }

    public double getLexicalDiversity() { return lexicalDiversity; }
    public void setLexicalDiversity(double lexicalDiversity) { this.lexicalDiversity = lexicalDiversity; }

    public double getAverageSentenceLength() { return averageSentenceLength; }
    public void setAverageSentenceLength(double averageSentenceLength) { this.averageSentenceLength = averageSentenceLength; }
}