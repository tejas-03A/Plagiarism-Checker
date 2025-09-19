package com.example.plagiarismchecker.service;

import com.example.plagiarismchecker.model.PlagiarismResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface PlagiarismService {
    PlagiarismResult checkPlagiarism(String text);
    PlagiarismResult analyzeSingleDocument(MultipartFile file) throws IOException;
    List<PlagiarismResult> compareDocuments(MultipartFile[] files) throws IOException;
}