package com.example.validator.Model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProcessMetrics {
    private Long processId;
    private Long throughput;
    private Long latency;
    private String uptime;
    private Long recordsProcessed;
    private LocalDateTime timestamp;
}
