package com.example.plagiarismchecker.model;

import java.util.Set;

public class TextAnalysisResult {
    private Integer wordCount;
    private Integer sentenceCount;
    private Double averageWordLength;
    private Set<String> uniqueWords;
    private Double lexicalDiversity;
    private Double readabilityScore;
    private String writingStyle;

    // Getters and setters
    public Integer getWordCount() { return wordCount; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount; }
    
    public Integer getSentenceCount() { return sentenceCount; }
    public void setSentenceCount(Integer sentenceCount) { this.sentenceCount = sentenceCount; }
    
    public Double getAverageWordLength() { return averageWordLength; }
    public void setAverageWordLength(Double averageWordLength) { this.averageWordLength = averageWordLength; }
    
    public Set<String> getUniqueWords() { return uniqueWords; }
    public void setUniqueWords(Set<String> uniqueWords) { this.uniqueWords = uniqueWords; }
    
    public Double getLexicalDiversity() { return lexicalDiversity; }
    public void setLexicalDiversity(Double lexicalDiversity) { this.lexicalDiversity = lexicalDiversity; }
    
    public Double getReadabilityScore() { return readabilityScore; }
    public void setReadabilityScore(Double readabilityScore) { this.readabilityScore = readabilityScore; }
    
    public String getWritingStyle() { return writingStyle; }
    public void setWritingStyle(String writingStyle) { this.writingStyle = writingStyle; }
}