package com.nano.search.processing.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SummarizationService {
    private static final int SUMMARY_MAX_LENGTH = 500;
    private static final int SAMPLE_LENGTH = 200;

    public String summarizeDocument(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        if (content.length() <= SUMMARY_MAX_LENGTH) {
            return content;
        }

        return sampleFromContent(content);
    }

    public String summarizeChunk(String content) {
        if (content == null || content.isEmpty()) {
            return "";
        }

        if (content.length() <= SAMPLE_LENGTH) {
            return content;
        }

        return sampleFromContent(content);
    }

    private String sampleFromContent(String content) {
        String[] sentences = content.split("[.!?]+");
        if (sentences.length == 0) {
            return content.substring(0, Math.min(SAMPLE_LENGTH, content.length()));
        }

        List<String> selected = new java.util.ArrayList<>();
        int totalLength = 0;

        for (String sentence : sentences) {
            sentence = sentence.trim();
            if (sentence.isEmpty()) continue;

            if (totalLength + sentence.length() <= SAMPLE_LENGTH) {
                selected.add(sentence);
                totalLength += sentence.length() + 1;
            } else {
                break;
            }
        }

        if (selected.isEmpty()) {
            return content.substring(0, Math.min(SAMPLE_LENGTH, content.length()));
        }

        return String.join(". ", selected) + ".";
    }
}

