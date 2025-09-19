package com.example.plagiarismchecker.config;

import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class NLPConfig {

    @Bean
    public SentenceDetectorME sentenceDetector() throws IOException {
        try (InputStream modelIn = new ClassPathResource("nlp-models/en-sent.bin").getInputStream()) {
            return new SentenceDetectorME(new SentenceModel(modelIn));
        }
    }

    @Bean
    public TokenizerME tokenizer() throws IOException {
        try (InputStream modelIn = new ClassPathResource("nlp-models/en-token.bin").getInputStream()) {
            return new TokenizerME(new TokenizerModel(modelIn));
        }
    }

    @Bean
    public POSTaggerME posTagger() throws IOException {
        try (InputStream modelIn = new ClassPathResource("nlp-models/en-pos-maxent.bin").getInputStream()) {
            return new POSTaggerME(new POSModel(modelIn));
        }
    }
}