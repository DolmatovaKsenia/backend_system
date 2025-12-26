package com.example.validator.DTO.Event;

import lombok.Data;

@Data
public class EventDTO {
    private String eventaction;
    private String triggernames;
    private Boolean activemobileflag;
    private Boolean activewebflag;
    private String property_key;
    private String property_value;
}
