package com.internship.scooterfleet.event;


import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.internship.scooterfleet.repository.EventRepository;

@Component
public class EventPersistenceListener  {
  private final EventRepository eventRepository;

  public EventPersistenceListener(EventRepository eventRepository){
    this.eventRepository = eventRepository;
  }

  @EventListener
  public void handleEvent(EventNotification notification){
    eventRepository.save(notification.event());

  }
  
}
