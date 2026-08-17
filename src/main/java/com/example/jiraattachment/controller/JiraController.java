package com.example.jiraattachment.controller;

import com.example.jiraattachment.model.JiraIssue;
import com.example.jiraattachment.service.CsvReaderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
public class JiraController {

    private final CsvReaderService csvReaderService;

    public JiraController(CsvReaderService csvReaderService) {
        this.csvReaderService = csvReaderService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/upload")
    public String uploadCsv(
            @RequestParam("file") MultipartFile file,
            Model model) {

        try {

            if (file.isEmpty()) {
                model.addAttribute("error", "Please select a CSV file.");
                return "index";
            }

            List<JiraIssue> issues = csvReaderService.readCsv(file);

            model.addAttribute("issues", issues);
            model.addAttribute("fileName", file.getOriginalFilename());

        } catch (Exception e) {

            e.printStackTrace();

            model.addAttribute(
                    "error",
                    "Error while reading CSV: " + e.getMessage()
            );

            return "index";
        }

        return "index";
    }
}