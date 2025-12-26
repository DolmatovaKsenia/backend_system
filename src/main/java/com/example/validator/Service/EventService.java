package com.example.validator.Service;

import com.example.validator.Model.Event;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public interface EventService {
    List<String> findEventByName(String name);
    List<Object> getAllEvents();
}
