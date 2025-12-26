package com.example.validator.DTO.Event;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EventResponse {
    private Boolean success;
    private EventDTO event;
}

