package com.example.validator.Model;

import com.opencsv.bean.CsvBindByPosition;
import jakarta.annotation.PostConstruct;
import lombok.Data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Data
public class SbolOnHoldEvent {
    @CsvBindByPosition(position = 0)
    private String externalId;
    @CsvBindByPosition(position = 1)
    private String eventaction;
    @CsvBindByPosition(position = 2)
    private String triggerNamesRaw;
    @CsvBindByPosition(position = 3)
    private Integer timeout;
    @CsvBindByPosition(position = 4)
    private String nextCondition;
    @CsvBindByPosition(position = 5)
    private String extraField1;
    @CsvBindByPosition(position = 6)
    private String extraField2;

    private List<String> triggerNamesList;

    @PostConstruct
    public void init() {
        parseTriggers();
    }

    private void parseTriggers() {
        if (triggerNamesRaw != null && !triggerNamesRaw.trim().isEmpty()) {
            triggerNamesList = Arrays.stream(triggerNamesRaw.split(",")).toList();
        } else {
            triggerNamesList = new ArrayList<>();
        }
    }
}
