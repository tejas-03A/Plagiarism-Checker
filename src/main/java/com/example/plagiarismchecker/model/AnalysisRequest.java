package com.example.plagiarismchecker.model;

public class AnalysisRequest {
    private String text;
    private String fileType;

    // Getters and Setters
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }
}