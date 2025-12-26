package com.example.validator.Service.Impl;

import com.example.validator.Model.*;
import com.example.validator.Repository.EventConfigRepository;
import com.example.validator.Repository.SourceRepository;
import com.example.validator.Repository.TemplateRepository;
import com.example.validator.Service.EventConfigService;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@Slf4j
public class EventConfigServiceImpl implements EventConfigService {
    @Autowired
    private EventConfigRepository eventConfigRepository;

    @Autowired
    private SourceRepository sourceRepository;

    @Autowired
    private TemplateRepository templateRepository;

    private EventConfig eventConfig;
    private List<Source> sources;

    private List<Template> templates;

    EventConfigServiceImpl() {

    }

    @PostConstruct
    public void init() {
        this.sources = loadFromCSV("sources.csv", Source.class, "sources");
        this.eventConfig = initializeEventConfig();

        this.templates = new ArrayList<>();
        Template templateType1 = new Template();
        templateType1.setId(1L);
        templateType1.setTemplateName("SBOL_ON_HOLD");
        templateType1.setTemplateDescription("SBOL_ON_HOLD description");
        Template templateType2 = new Template();
        templateType2.setId(2L);
        templateType2.setTemplateName("SBOL_FILTERED");
        templateType2.setTemplateDescription("SBOL_FILTERED description");
        this.templates.add(templateType1);
        this.templates.add(templateType2);
        initializeInDatabase();
    }

    private EventConfig initializeEventConfig() {
        List<EventConfig> existingConfigs = eventConfigRepository.findAll();
        if (!existingConfigs.isEmpty()) {
            log.info("Using existing EventConfig with id: {}", existingConfigs.get(0).getId());
            return existingConfigs.get(0);
        } else {
            EventConfig newConfig = new EventConfig();
            EventConfig savedConfig = eventConfigRepository.save(newConfig);
            log.info("Created new EventConfig with id: {}", savedConfig.getId());
            return savedConfig;
        }
    }

    private void initializeInDatabase() {
        for (Source csvSource : sources) {
            Optional<Source> existingSource = sourceRepository.findBySourceName(csvSource.getSourceName());
            if (existingSource.isEmpty()) {
                Source newSource = new Source();
                newSource.setSourceName(csvSource.getSourceName());
                newSource.setDescription(csvSource.getDescription());
                sourceRepository.save(newSource);
                log.info("Created source in database: {}", csvSource.getSourceName());
            }
        }

        for (Template template : templates) {
            Optional<Template> existingTemplate = templateRepository.findByTemplateName(template.getTemplateName());
            if (existingTemplate.isEmpty()) {
                Template newTemplate = new Template();
                newTemplate.setTemplateName(template.getTemplateName());
                newTemplate.setTemplateDescription(template.getTemplateDescription());
                templateRepository.save(newTemplate);
                log.info("Created action in database: {}", template.getTemplateName());
            }
        }
    }

    @Override
    public void saveSourceOption(String sourceName) {
        if (eventConfig == null) {
            log.warn("EventConfig is null, initializing...");
            this.eventConfig = initializeEventConfig();
        }

        Source source = sourceRepository.findBySourceName(sourceName)
                .orElseThrow(() -> {
                    log.error("Could not find source {} in database", sourceName);
                    return new NoSuchElementException("Source not found: " + sourceName);
                });
        eventConfig.setSource(source);
        eventConfigRepository.save(eventConfig);
        log.info("Successfully saved source: {} to EventConfig id: {}", sourceName, eventConfig.getId());
    }

    public <T> List<T> loadFromCSV(String fileName, Class<T> type, String naming) {
        List<T> loadedList = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            Reader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));

            HeaderColumnNameMappingStrategy<T> strategy = new HeaderColumnNameMappingStrategy<>();
            strategy.setType(type);

            CsvToBean<T> csvToBean = new CsvToBeanBuilder<T>(reader)
                    .withMappingStrategy(strategy)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .withSeparator(';')
                    .build();

            loadedList = csvToBean.parse();
            log.info("Successfully loaded {} {}", loadedList.size(), naming);

        } catch (IOException e) {
            log.error("Error loading CSV file {}: {}", fileName, e.getMessage());
        }
        return loadedList;
    }

    @Override
    public void saveTemplateOption(String templateName) {
        if (eventConfig == null) {
            this.eventConfig = initializeEventConfig();
        }

        Template template = templateRepository.findByTemplateName(templateName)
                .orElseThrow(() -> {
                    log.error("Could not find template {} in database", templateName);
                    return new NoSuchElementException("Template not found: " + templateName);
                });
        eventConfig.setTemplate(template);
        eventConfigRepository.save(eventConfig);
        log.info("Successfully saved template: {} to EventConfig id: {}", templateName, eventConfig.getId());
    }

    @Override
    public List<Source> getAllSources() {
        return sourceRepository.findAll();
    }


    @Override
    public List<Template> getAllTemplates() {
        return templateRepository.findAll();
    }
}