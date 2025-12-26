package com.example.validator.Controller;

import com.example.validator.DTO.Source.SourceRequest;
import com.example.validator.DTO.Template.TemplateRequest;
import com.example.validator.Model.Source;
import com.example.validator.Model.Template;
import com.example.validator.Service.EventConfigService;
import com.example.validator.Service.EventService;
import com.example.validator.Service.Impl.EventServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

@RestController
@RequestMapping("/config")
@CrossOrigin(origins = "http://localhost:3000")
@Slf4j
public class EventConfigController {
    @Autowired
    private final EventConfigService eventConfigService;

    private final EventService eventService;

    public EventConfigController(EventConfigService eventConfigService, EventService eventService) {
        this.eventConfigService = eventConfigService;
        this.eventService = eventService;
    }

    @PostMapping("source")
    public ResponseEntity setSource(@RequestBody SourceRequest request) {
        String sourceOption = request.getSourceName();
        log.info("Setting source option {}", sourceOption);
        try {
            eventConfigService.saveSourceOption(sourceOption);
            log.info("Saved source option {}", sourceOption);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
    

    @PostMapping("template")
    public ResponseEntity setTemplate(@RequestBody TemplateRequest request) {
        String templateOption = request.getTemplateName();
        log.info("Setting template option {}", templateOption);
        try {
            eventConfigService.saveTemplateOption(templateOption);
            log.info("Saved template option {}", templateOption);
            if (Objects.equals(templateOption, "SBOL_FILTERED")) {
                ((EventServiceImpl) eventService).setFlagFiltered(true);
            }
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("getAllSources")
    public ResponseEntity<List<Source>> getAllSources() {
        log.info("Showing list of sources");
        return new ResponseEntity<>(eventConfigService.getAllSources(), HttpStatus.OK);
    }

    @GetMapping("getAllTemplates")
    public ResponseEntity<List<Template>> getAllTemplates() {
        log.info("Showing list of templates");
        return new ResponseEntity<>(eventConfigService.getAllTemplates(), HttpStatus.OK);
    }
}
