package com.example.validator.Model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Table(name = "Triggers")
@Entity
public class Trigger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String event1;

    private String event2;

    private Long duration;
}
