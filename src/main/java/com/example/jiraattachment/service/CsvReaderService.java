package com.example.jiraattachment.service;

import com.example.jiraattachment.model.Attachment;
import com.example.jiraattachment.model.JiraIssue;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvReaderService {

	public List<JiraIssue> readCsv(MultipartFile file) throws Exception {

	    List<JiraIssue> issues = new ArrayList<>();

	    try (BufferedReader reader = new BufferedReader(
	            new InputStreamReader(
	                    file.getInputStream(),
	                    StandardCharsets.UTF_8))) {

	        CSVFormat format = CSVFormat.DEFAULT.builder()
	                .setHeader()
	                .setSkipHeaderRecord(true)
	                .setIgnoreEmptyLines(true)
	                .build();

	        try (CSVParser csvParser = format.parse(reader)) {

	            List<String> headers = csvParser.getHeaderNames();

	            for (CSVRecord record : csvParser) {

	                String issueKey = getValue(record, "Issue key");
	                String summary = getValue(record, "Summary");

	                JiraIssue issue = new JiraIssue(issueKey, summary);

	                /*
	                 * IMPORTANT:
	                 * Your CSV contains multiple columns with the same
	                 * header name: "Attachment".
	                 *
	                 * Therefore, we must read the attachment columns
	                 * using their column INDEX, not their column name.
	                 */

	                for (int i = 0; i < headers.size(); i++) {

	                    String header = headers.get(i);

	                    if ("Attachment".equalsIgnoreCase(header)) {

	                        String attachmentValue = record.get(i);

	                        if (attachmentValue != null
	                                && !attachmentValue.trim().isEmpty()) {

	                            Attachment attachment =
	                                    parseAttachment(attachmentValue);

	                            if (attachment != null) {

	                                issue.addAttachment(attachment);

	                                System.out.println(
	                                        "Attachment found -> Issue: "
	                                                + issueKey
	                                                + " | File: "
	                                                + attachment.getFileName()
	                                                + " | URL: "
	                                                + attachment.getUrl()
	                                );
	                            }
	                        }
	                    }
	                }

	                issues.add(issue);
	            }
	        }
	    }

	    return issues;
	}

    private String getValue(CSVRecord record, String columnName) {

        try {
            if (record.isMapped(columnName)) {
                return record.get(columnName);
            }
        } catch (Exception e) {
            // Ignore missing column
        }

        return "";
    }

    private Attachment parseAttachment(String attachmentValue) {

        /*
         * Example:
         *
         * 29/07/2026 11:09 AM;
         * 63a582b3030d706ab0e33fa4;
         * image-20260729-053508.png;
         * https://indussoftware.atlassian.net/rest/api/3/attachment/content/285008
         */

        String[] parts = attachmentValue.split(";");

        if (parts.length < 4) {
            return null;
        }

        String fileName = parts[2].trim();
        String url = parts[3].trim();

        if (fileName.isEmpty() || url.isEmpty()) {
            return null;
        }

        return new Attachment(fileName, url);
    }
}