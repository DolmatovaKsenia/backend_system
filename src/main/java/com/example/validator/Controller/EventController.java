package com.example.validator.Controller;

import com.example.validator.DTO.Event.EventRequest;
import com.example.validator.Model.Event;
import com.example.validator.Model.Trigger;
import com.example.validator.Service.EventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/events")
@CrossOrigin(origins = "http://localhost:3000")
@Slf4j
public class EventController {
    @Autowired
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("getAllEvents")
    public List<Object> allEvents() {
        return eventService.getAllEvents();
    }

    @PostMapping("search")
    public ResponseEntity<List<String>> eventSearch(@RequestBody String eventName) {
        log.info("Searching for event: '" + eventName + "'");
        List<String> event = eventService.findEventByName(eventName);
        if (!event.isEmpty()) {
            return new ResponseEntity<>(event, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(null, HttpStatusCode.valueOf(404));
        }
    }

//    @PostMapping("trigger")
//    public ResponseEntity<Trigger> eventTrigger(@RequestBody EventRequest request) {
//        String eventName1 = request.getEventName1().trim();
//        String eventName2 = request.getEventName2().trim();
//        Long duration = request.getDuration();
//        log.info("Searching for event: '" + eventName1 + "'");
//        Event event1 = eventService.findEventByName(eventName1).orElse(null);
//
//        if (event1 != null) {
//            log.info("Event found: " + event1.getEventaction());
//            log.info("Searching for event: '" + eventName2 + "'");
//            Event event2 = eventService.findEventByName(eventName2).orElse(null);
//            if (event2 != null) {
//                log.info("Event found: " + event2.getEventaction());
//                Trigger trigger = new Trigger();
//                trigger.setEvent1(event1.getEventaction());
//                trigger.setEvent2(event2.getEventaction());
//                trigger.setDuration(duration);
//                return new ResponseEntity<>(trigger, HttpStatusCode.valueOf(200));
//            } else {
//                log.error("Event not found: " + eventName2);
//                return new ResponseEntity<>(null, HttpStatusCode.valueOf(404));
//            }
//        } else {
//            log.error("Event not found: " + eventName1);
//            return new ResponseEntity<>(null, HttpStatusCode.valueOf(404));
//        }
//    }
}
