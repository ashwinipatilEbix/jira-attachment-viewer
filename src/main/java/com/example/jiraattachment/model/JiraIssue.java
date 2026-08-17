package com.example.jiraattachment.model;

import java.util.ArrayList;
import java.util.List;

public class JiraIssue {

    private String issueKey;
    private String summary;

    private List<Attachment> attachments = new ArrayList<>();

    public JiraIssue() {
    }

    public JiraIssue(String issueKey, String summary) {
        this.issueKey = issueKey;
        this.summary = summary;
    }

    public String getIssueKey() {
        return issueKey;
    }

    public void setIssueKey(String issueKey) {
        this.issueKey = issueKey;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<Attachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<Attachment> attachments) {
        this.attachments = attachments;
    }

    public void addAttachment(Attachment attachment) {
        this.attachments.add(attachment);
    }

    @Override
    public String toString() {
        return "JiraIssue{" +
                "issueKey='" + issueKey + '\'' +
                ", summary='" + summary + '\'' +
                ", attachments=" + attachments +
                '}';
    }
}