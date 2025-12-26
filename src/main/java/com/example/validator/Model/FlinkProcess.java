package com.example.validator.Model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "flink_processes")
@RequiredArgsConstructor
public class FlinkProcess {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String processName;
    private String processDescription;

    @Enumerated(EnumType.STRING)
    private ProcessStatus status;

    private String version;
    private String config;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FlinkProcess(String id, String processName, String processDescription, String status, String version, String config) {
        this.processName = processName;
        this.processDescription = processDescription;
        this.status = ProcessStatus.valueOf(status);
        this.version = version;
        this.config = config;
        this.id = Long.parseLong(id);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
