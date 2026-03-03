package com.example.dto;

import java.time.LocalDateTime;
import java.util.List;

public record IngestResponse(
        String status,
        int chunksGenerated,
        List<String> chunkIds,
        LocalDateTime processedAt
) {}
