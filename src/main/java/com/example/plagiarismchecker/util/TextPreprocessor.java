package com.example.plagiarismchecker.util;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class TextPreprocessor {

    public String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return text.toLowerCase()
                .replaceAll("[^a-zA-Z0-9\\s]", " ") // Remove special characters
                .replaceAll("\\s+", " ") // Normalize whitespace
                .trim();
    }

    public List<String> tokenize(String text) {
        return Arrays.stream(cleanText(text).split("\\s+"))
                .filter(word -> word.length() > 2) // Remove short words
                .collect(Collectors.toList());
    }

    public String removeStopWords(String text) {
        List<String> stopWords = Arrays.asList(
            "the", "and", "is", "in", "it", "to", "of", "for", "on", "with", "as", "by", "at"
        );

        return Arrays.stream(text.split("\\s+"))
                .filter(word -> !stopWords.contains(word.toLowerCase()) && word.length() > 2)
                .collect(Collectors.joining(" "));
    }

    public String stemText(String text) {
        // Basic stemming - consider integrating Porter Stemmer or Snowball
        return text.replaceAll("ing$|ed$|s$|es$", "");
    }

    public String normalizeText(String text) {
        return stemText(removeStopWords(cleanText(text)));
    }
}