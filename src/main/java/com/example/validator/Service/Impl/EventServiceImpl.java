package com.example.validator.Service.Impl;

import com.example.validator.Model.Event;
import com.example.validator.Model.SbolOnHoldEvent;
import com.example.validator.Service.EventService;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class EventServiceImpl implements EventService {
    private List<Event> filteredEvents;
    private List<SbolOnHoldEvent> sbolOnHoldEvents;
    private Boolean flagFiltered = false;

    public EventServiceImpl() {
        reloadEvents();
    }

    public void setFlagFiltered(boolean flagFiltered) {
        if (this.flagFiltered != flagFiltered) {
            this.flagFiltered = flagFiltered;
            reloadEvents();
        }
    }

    private void reloadEvents() {
        if (this.flagFiltered) {
            this.filteredEvents = loadFilteredFromCSV();
            this.sbolOnHoldEvents = null;
            log.info("Reloaded filtered events with {} records", this.filteredEvents.size());
        } else {
            this.filteredEvents = null;
            this.sbolOnHoldEvents = loadHoldFromCSV();
            log.info("Reloaded sbol on hold events with {} records", this.sbolOnHoldEvents.size());
        }
    }

    @Override
    public List<String> findEventByName(String searchTerm) {
        searchTerm = searchTerm.substring(16, searchTerm.length() - 2);
        if (!StringUtils.hasText(searchTerm)) {
            return new ArrayList<>();
        }

        String search = searchTerm.trim().toLowerCase();
        if (this.flagFiltered) {
            List<String> suggestions = filteredEvents.stream()
                    .filter(event -> {
                        if (event.getEventaction() == null) {
                            return false;
                        }
                        String eventAction = event.getEventaction().toLowerCase();
                        boolean foundInAction = eventAction.contains(search);
                        boolean foundInTriggers = event.getTriggernames() != null &&
                                event.getTriggernames().toLowerCase().contains(search);

                        return foundInAction || foundInTriggers;
                    })
                    .map(Event::getEventaction)
                    .distinct()
                    .sorted((s1, s2) -> {
                        boolean s1StartsWith = s1.toLowerCase().startsWith(search);
                        boolean s2StartsWith = s2.toLowerCase().startsWith(search);

                        if (s1StartsWith && !s2StartsWith) return -1;
                        if (!s1StartsWith && s2StartsWith) return 1;
                        return s1.compareToIgnoreCase(s2);
                    })
                    .limit(10)
                    .collect(Collectors.toList());

            log.info("Found {} suggestions for: '{}'", suggestions.size(), searchTerm);
            return suggestions;
        } else {
            List<String> suggestions = sbolOnHoldEvents.stream()
                    .filter(event -> {
                        if (event.getEventaction() == null) {
                            return false;
                        }
                        String eventAction = event.getEventaction().toLowerCase();
                        boolean foundInAction = eventAction.contains(search);
                        boolean foundInTriggers = event.getTriggerNamesRaw() != null &&
                                event.getTriggerNamesRaw().toLowerCase().contains(search);

                        return foundInAction || foundInTriggers;
                    })
                    .map(SbolOnHoldEvent::getEventaction)
                    .distinct()
                    .sorted((s1, s2) -> {
                        boolean s1StartsWith = s1.toLowerCase().startsWith(search);
                        boolean s2StartsWith = s2.toLowerCase().startsWith(search);

                        if (s1StartsWith && !s2StartsWith) return -1;
                        if (!s1StartsWith && s2StartsWith) return 1;
                        return s1.compareToIgnoreCase(s2);
                    })
                    .limit(10)
                    .collect(Collectors.toList());

            log.info("Found {} suggestions for: '{}'", suggestions.size(), searchTerm);
            return suggestions;
        }

    }

    @Override
    public List<Object> getAllEvents() {
        if (this.flagFiltered) {
            return Collections.singletonList(filteredEvents);
        } else {
            return Collections.singletonList(sbolOnHoldEvents);
        }
    }

    public List<Event> loadFilteredFromCSV() {
        String fileName = "events_sbol_filtered.csv";
        List<Event> eventList = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            Reader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
            BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()));
            String headers = br.readLine();
            log.info("CSV Headers: {}", headers);
            br.close();
            CsvToBean<Event> csvToBean = new CsvToBeanBuilder<Event>(reader)
                    .withType(Event.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .withSeparator(';')
                    .build();

            eventList = csvToBean.parse();

            log.info("Successfully loaded {} events from {}", eventList.size(), fileName);

        } catch (IOException e) {
            log.error("Error loading CSV file {}: {}", fileName, e.getMessage());
        }
        return eventList;
    }

    public List<SbolOnHoldEvent> loadHoldFromCSV() {
        String fileName = "sbol_on_hold.csv";
        List<SbolOnHoldEvent> sbolOnHoldList = new ArrayList<>();
        try {
            ClassPathResource resource = new ClassPathResource(fileName);
            Reader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
            String[] headers = {
                    "externalId",
                    "eventAction",
                    "triggerNamesRaw",
                    "timeout",
                    "nextCondition",
                    "extraField1",
                    "extraField2"
            };
            log.info("CSV Headers: {}", Arrays.stream(headers).toList());
            CsvToBean<SbolOnHoldEvent> csvToBean = new CsvToBeanBuilder<SbolOnHoldEvent>(reader)
                    .withType(SbolOnHoldEvent.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .withIgnoreEmptyLine(true)
                    .withSeparator(';')
                    .build();

            sbolOnHoldList = csvToBean.parse();

            log.info("Successfully loaded {} events from {}", sbolOnHoldList.size(), fileName);

        } catch (IOException e) {
            log.error("Error loading CSV file {}: {}", fileName, e.getMessage());
        }
        return sbolOnHoldList;
    }
}
