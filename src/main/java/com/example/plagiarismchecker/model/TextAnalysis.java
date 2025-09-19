package com.example.plagiarismchecker.model;

import java.util.Set;
import java.util.HashSet;

public class TextAnalysis {
    private int wordCount;
    private int sentenceCount;
    private double averageWordLength;
    private double readabilityScore;
    private double lexicalDiversity;
    private String writingStyle;
    private Set<String> uniqueWords;
    
    // Default constructor
    public TextAnalysis() {
        this.uniqueWords = new HashSet<>();
        this.writingStyle = "Unknown";
    }
    
    // Parameterized constructor
    public TextAnalysis(int wordCount, int sentenceCount, double averageWordLength, 
                       double readabilityScore, double lexicalDiversity, 
                       String writingStyle, Set<String> uniqueWords) {
        this.wordCount = wordCount;
        this.sentenceCount = sentenceCount;
        this.averageWordLength = averageWordLength;
        this.readabilityScore = readabilityScore;
        this.lexicalDiversity = lexicalDiversity;
        this.writingStyle = writingStyle;
        this.uniqueWords = uniqueWords != null ? uniqueWords : new HashSet<>();
    }
    
    // Getters and Setters
    public int getWordCount() {
        return wordCount;
    }
    
    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }
    
    public int getSentenceCount() {
        return sentenceCount;
    }
    
    public void setSentenceCount(int sentenceCount) {
        this.sentenceCount = sentenceCount;
    }
    
    public double getAverageWordLength() {
        return averageWordLength;
    }
    
    public void setAverageWordLength(double averageWordLength) {
        this.averageWordLength = averageWordLength;
    }
    
    public double getReadabilityScore() {
        return readabilityScore;
    }
    
    public void setReadabilityScore(double readabilityScore) {
        this.readabilityScore = readabilityScore;
    }
    
    public double getLexicalDiversity() {
        return lexicalDiversity;
    }
    
    public void setLexicalDiversity(double lexicalDiversity) {
        this.lexicalDiversity = lexicalDiversity;
    }
    
    public String getWritingStyle() {
        return writingStyle;
    }
    
    public void setWritingStyle(String writingStyle) {
        this.writingStyle = writingStyle;
    }
    
    public Set<String> getUniqueWords() {
        return uniqueWords;
    }
    
    public void setUniqueWords(Set<String> uniqueWords) {
        this.uniqueWords = uniqueWords;
    }
    
    // Helper method to add unique words
    public void addUniqueWord(String word) {
        if (this.uniqueWords == null) {
            this.uniqueWords = new HashSet<>();
        }
        this.uniqueWords.add(word);
    }
    
    // Helper method to get the number of unique words
    public int getUniqueWordCount() {
        return uniqueWords != null ? uniqueWords.size() : 0;
    }
    
    @Override
    public String toString() {
        return "TextAnalysis{" +
                "wordCount=" + wordCount +
                ", sentenceCount=" + sentenceCount +
                ", averageWordLength=" + averageWordLength +
                ", readabilityScore=" + readabilityScore +
                ", lexicalDiversity=" + lexicalDiversity +
                ", writingStyle='" + writingStyle + '\'' +
                ", uniqueWords=" + (uniqueWords != null ? uniqueWords.size() : 0) +
                '}';
    }
}