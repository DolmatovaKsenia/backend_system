package com.example.validator.DTO.Source;

import lombok.Data;

@Data
public class SourceResponse {
    private boolean success;
    private SourceDTO source;
}
