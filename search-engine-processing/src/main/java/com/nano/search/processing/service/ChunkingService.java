package com.nano.search.processing.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkingService {
    private static final int DEFAULT_CHUNK_SIZE = 1000;
    private static final int DEFAULT_CHUNK_OVERLAP = 200;

    public List<String> recursiveChunk(String content) {
        return recursiveChunk(content, DEFAULT_CHUNK_SIZE, DEFAULT_CHUNK_OVERLAP);
    }

    public List<String> recursiveChunk(String content, int chunkSize, int chunkOverlap) {
        List<String> chunks = new ArrayList<>();
        
        if (content == null || content.isEmpty()) {
            return chunks;
        }

        if (content.length() <= chunkSize) {
            chunks.add(content);
            return chunks;
        }

        int start = 0;
        while (start < content.length()) {
            int end = Math.min(start + chunkSize, content.length());
            
            if (end < content.length()) {
                int lastNewline = content.lastIndexOf('\n', end);
                int lastPeriod = content.lastIndexOf('.', end);
                int lastSpace = content.lastIndexOf(' ', end);
                
                int splitPoint = end;
                if (lastNewline > start && lastNewline > end - chunkSize / 2) {
                    splitPoint = lastNewline + 1;
                } else if (lastPeriod > start && lastPeriod > end - chunkSize / 2) {
                    splitPoint = lastPeriod + 1;
                } else if (lastSpace > start && lastSpace > end - chunkSize / 2) {
                    splitPoint = lastSpace + 1;
                }
                
                end = splitPoint;
            }
            
            String chunk = content.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            
            start = Math.max(start + 1, end - chunkOverlap);
        }
        
        return chunks;
    }
}

