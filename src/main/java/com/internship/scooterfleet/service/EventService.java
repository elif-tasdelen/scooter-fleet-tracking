package com.internship.scooterfleet.service;
import com.internship.scooterfleet.entity.EventType;
import java.util.List;
import java.util.stream.Collectors;

import com.internship.scooterfleet.dto.EventResponse;
import com.internship.scooterfleet.entity.Event;
import org.springframework.stereotype.Service;
import com.internship.scooterfleet.repository.EventRepository;

@Service
public class EventService {
  private final EventRepository eventRepository;

  public EventService(EventRepository eventRepository){
    this.eventRepository = eventRepository;
  }
  
public List<EventResponse> getEvents(EventType type, String scooterId,int page, int size){
    List<Event> allEvents = eventRepository.findAll();
    List<Event> filtered = allEvents;

    if(type != null){
      filtered = filtered.stream().filter(event -> event.getType() == type).collect(Collectors.toList());
 
    }
    if(scooterId != null){
      filtered = filtered.stream().filter(event -> event.getScooter().getScooterId().equals(scooterId)).collect(Collectors.toList());
    }
    List<EventResponse> result = filtered.stream().map(event -> new EventResponse(
      event.getScooter().getScooterId(),
      event.getType(),
      event.getDescription(),
      event.getTimestamp()
    )).collect(Collectors.toList());
    
    int fromIndex = page * size;
    int toIndex = Math.min(fromIndex + size, result.size());
    if(fromIndex >= result.size()){
      return List.of();
    }
    else{

      List<EventResponse> pagedResult = result.subList(fromIndex, toIndex);
      return pagedResult;
    }
}

}
