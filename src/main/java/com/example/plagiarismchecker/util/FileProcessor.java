package com.example.plagiarismchecker.util;

import org.apache.commons.io.IOUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class FileProcessor {

    public String extractText(MultipartFile file) throws IOException {
        // For text-based files
        if (file.getContentType() != null && file.getContentType().startsWith("text/")) {
            return IOUtils.toString(file.getInputStream(), StandardCharsets.UTF_8);
        }

        // For PDF, DOC, DOCX - you would integrate Apache POI or PDFBox here
        String filename = file.getOriginalFilename();
        if (filename != null) {
            String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
            
            switch (extension) {
                case "pdf":
                    return extractTextFromPDF(file);
                case "doc":
                case "docx":
                    return extractTextFromWord(file);
                default:
                    return IOUtils.toString(file.getInputStream(), StandardCharsets.UTF_8);
            }
        }

        throw new IOException("Unsupported file format");
    }

    private String extractTextFromPDF(MultipartFile file) throws IOException {
        // Placeholder for PDF extraction - integrate PDFBox
        return "PDF text extraction would be implemented here with Apache PDFBox";
    }

    private String extractTextFromWord(MultipartFile file) throws IOException {
        // Placeholder for Word extraction - integrate Apache POI
        return "Word document text extraction would be implemented here with Apache POI";
    }

    public boolean isSupportedFileType(String filename) {
        if (filename == null) return false;
        
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return extension.matches("txt|pdf|doc|docx");
    }
}