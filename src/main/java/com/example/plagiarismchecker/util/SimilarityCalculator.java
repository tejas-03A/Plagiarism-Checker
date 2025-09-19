package com.example.plagiarismchecker.util;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class SimilarityCalculator {

    public double calculateCosineSimilarity(String text1, String text2) {
        Map<String, Integer> vector1 = createTermFrequencyVector(text1);
        Map<String, Integer> vector2 = createTermFrequencyVector(text2);

        Set<String> allTerms = new HashSet<>();
        allTerms.addAll(vector1.keySet());
        allTerms.addAll(vector2.keySet());

        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        for (String term : allTerms) {
            int freq1 = vector1.getOrDefault(term, 0);
            int freq2 = vector2.getOrDefault(term, 0);

            dotProduct += freq1 * freq2;
            norm1 += freq1 * freq1;
            norm2 += freq2 * freq2;
        }

        return norm1 == 0 || norm2 == 0 ? 0 : dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    public double calculateJaccardSimilarity(String text1, String text2) {
        Set<String> set1 = Arrays.stream(text1.split("\\s+"))
                .collect(Collectors.toSet());
        Set<String> set2 = Arrays.stream(text2.split("\\s+"))
                .collect(Collectors.toSet());

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0 : (double) intersection.size() / union.size();
    }

    public double calculateLevenshteinDistance(String text1, String text2) {
        int[][] dp = new int[text1.length() + 1][text2.length() + 1];

        for (int i = 0; i <= text1.length(); i++) {
            for (int j = 0; j <= text2.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = min(
                        dp[i - 1][j - 1] + costOfSubstitution(text1.charAt(i - 1), text2.charAt(j - 1)),
                        dp[i - 1][j] + 1,
                        dp[i][j - 1] + 1
                    );
                }
            }
        }

        int maxLength = Math.max(text1.length(), text2.length());
        return maxLength == 0 ? 0 : 1.0 - (double) dp[text1.length()][text2.length()] / maxLength;
    }

    private int costOfSubstitution(char a, char b) {
        return a == b ? 0 : 1;
    }

    private int min(int... numbers) {
        return Arrays.stream(numbers).min().orElse(Integer.MAX_VALUE);
    }

    private Map<String, Integer> createTermFrequencyVector(String text) {
        return Arrays.stream(text.split("\\s+"))
                .filter(word -> word.length() > 2)
                .collect(Collectors.toMap(
                        word -> word,
                        word -> 1,
                        Integer::sum
                ));
    }

    public double calculateOverallSimilarity(String text1, String text2) {
        double cosine = calculateCosineSimilarity(text1, text2);
        double jaccard = calculateJaccardSimilarity(text1, text2);
        double levenshtein = calculateLevenshteinDistance(text1, text2);

        // Weighted average
        return (cosine * 0.5 + jaccard * 0.3 + levenshtein * 0.2);
    }
}