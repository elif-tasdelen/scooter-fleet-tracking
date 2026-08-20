package com.internship.scooterfleet.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import com.internship.scooterfleet.service.EventService;
import java.util.List;
import com.internship.scooterfleet.entity.EventType;
import com.internship.scooterfleet.dto.EventResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/v1")
public class EventController {
  private final EventService eventService;
  public EventController(EventService eventService){
    this.eventService=eventService;
  }

  @GetMapping("/events")
  public List<EventResponse> getEvents(@RequestParam(required = false) EventType type, @RequestParam(required = false) String scooterId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
      return eventService.getEvents(type, scooterId,page,size);

  }
  


}
