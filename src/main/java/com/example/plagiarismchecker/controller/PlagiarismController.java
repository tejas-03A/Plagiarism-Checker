package com.example.plagiarismchecker.controller;

import com.example.plagiarismchecker.model.AnalysisResponse;
import com.example.plagiarismchecker.model.PlagiarismResult;
import com.example.plagiarismchecker.service.PlagiarismService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/")
public class PlagiarismController {

    private final PlagiarismService plagiarismService;

    public PlagiarismController(PlagiarismService plagiarismService) {
        this.plagiarismService = plagiarismService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("message", "Upload documents for plagiarism analysis");
        return "index";
    }

    @PostMapping("/analyze-single")
    public String analyzeSingleDocument(@RequestParam("file") MultipartFile file, Model model) {
        try {
            PlagiarismResult result = plagiarismService.analyzeSingleDocument(file);
            model.addAttribute("result", result);
            model.addAttribute("success", "Analysis completed successfully");
        } catch (IOException e) {
            model.addAttribute("error", "Error processing file: " + e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Analysis failed: " + e.getMessage());
        }
        return "index";
    }

    @PostMapping("/compare")
    public String compareDocuments(@RequestParam("files") MultipartFile[] files, Model model) {
        try {
            if (files.length < 2) {
                model.addAttribute("error", "Please upload at least 2 files for comparison");
                return "index";
            }

            List<PlagiarismResult> results = plagiarismService.compareDocuments(files);
            model.addAttribute("results", results);
            model.addAttribute("success", "Comparison completed successfully");
        } catch (IOException e) {
            model.addAttribute("error", "Error processing files: " + e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Comparison failed: " + e.getMessage());
        }
        return "index";
    }

    // REST API endpoints
    @PostMapping("/api/analyze-single")
    @ResponseBody
    public ResponseEntity<AnalysisResponse> analyzeSingleApi(@RequestParam("file") MultipartFile file) {
        try {
            PlagiarismResult result = plagiarismService.analyzeSingleDocument(file);
            return ResponseEntity.ok(new AnalysisResponse(true, "Analysis successful", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new AnalysisResponse(false, "Analysis failed: " + e.getMessage(), null));
        }
    }

    @PostMapping("/api/compare")
    @ResponseBody
    public ResponseEntity<AnalysisResponse> compareApi(@RequestParam("files") MultipartFile[] files) {
        try {
            List<PlagiarismResult> results = plagiarismService.compareDocuments(files);
            return ResponseEntity.ok(new AnalysisResponse(true, "Comparison successful", results));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new AnalysisResponse(false, "Comparison failed: " + e.getMessage(), null));
        }
    }
}