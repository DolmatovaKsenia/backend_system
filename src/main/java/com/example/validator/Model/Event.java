package com.example.validator.Model;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvBindByPosition;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Objects;

@Data
public class Event {
    @CsvBindByPosition(position = 0)
    private String eventaction;

    @CsvBindByPosition(position = 1)
    private String triggernames;

    @CsvBindByPosition(position = 2)
    private String activemobileflag;

    @CsvBindByPosition(position = 3)
    private String activewebflag;

    @CsvBindByPosition(position = 4)
    private String property_key;

    @CsvBindByPosition(position = 5)
    private String property_value;

    @Transient
    private Boolean activeMobile;

    @Transient
    private Boolean activeWeb;

    public Boolean getActiveMobile() {
        return "1".equals(activemobileflag);
    }

    public Boolean getActiveWeb() {
        return "1".equals(activewebflag);
    }
}
