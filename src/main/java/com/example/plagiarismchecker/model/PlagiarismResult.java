package com.example.plagiarismchecker.model;

import java.util.List;

public class PlagiarismResult {
    private Double plagiarismProbability;
    private String riskLevel;
    private TextAnalysisResult textAnalysisResult;
    private String contentPreview;
    private List<String> keyFindings;
    private String fileName;
    private List<String> comparisonResults;

    // Getters and setters
    public Double getPlagiarismProbability() { return plagiarismProbability; }
    public void setPlagiarismProbability(Double plagiarismProbability) { this.plagiarismProbability = plagiarismProbability; }
    
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    
    public TextAnalysisResult getTextAnalysisResult() { return textAnalysisResult; }
    public void setTextAnalysisResult(TextAnalysisResult textAnalysisResult) { this.textAnalysisResult = textAnalysisResult; }
    
    public String getContentPreview() { return contentPreview; }
    public void setContentPreview(String contentPreview) { this.contentPreview = contentPreview; }
    
    public List<String> getKeyFindings() { return keyFindings; }
    public void setKeyFindings(List<String> keyFindings) { this.keyFindings = keyFindings; }
    
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    
    public List<String> getComparisonResults() { return comparisonResults; }
    public void setComparisonResults(List<String> comparisonResults) { this.comparisonResults = comparisonResults; }
    
    // Add this method to fix the template error
    public String getFormattedProbability() {
        if (plagiarismProbability == null) {
            return "0.00%";
        }
        return String.format("%.2f%%", plagiarismProbability);
    }
}