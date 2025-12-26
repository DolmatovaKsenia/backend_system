package com.example.validator.Model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Templates")
@Data
public class Template {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "template_id")
    private Long id;

    @Column(name = "template_name")
    private String templateName;

    @Column(name = "template_description")
    private String templateDescription;
}
