package com.example.validator.DTO.Process;

import lombok.Data;

@Data
public class ProcessCreateRequest {
    private String name;
    private String description;
    private String version;
    private String config;
}
