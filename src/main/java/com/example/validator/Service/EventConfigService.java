package com.example.validator.Service;

import com.example.validator.Model.Source;
import com.example.validator.Model.Template;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface EventConfigService {
    void saveSourceOption(String sourceName);
    void saveTemplateOption(String templateName);
    List<Source> getAllSources();
    List<Template> getAllTemplates();
}
