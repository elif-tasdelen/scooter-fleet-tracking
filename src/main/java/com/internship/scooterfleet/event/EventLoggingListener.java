package com.internship.scooterfleet.event;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import com.internship.scooterfleet.entity.Event;

@Component
public class EventLoggingListener {

  private static final Logger logger = LoggerFactory.getLogger(EventLoggingListener.class);
  @EventListener
  public void handleEvent(EventNotification notification){

  Event event = notification.event();
logger.info("event_type={} scooter_id={} description={}", 
    event.getType(), 
    event.getScooter().getScooterId(), 
    event.getDescription());
  }
}
