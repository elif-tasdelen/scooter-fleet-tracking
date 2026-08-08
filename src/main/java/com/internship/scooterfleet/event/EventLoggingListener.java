package com.internship.scooterfleet.event;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class EventLoggingListener {

  private static final Logger logger = LoggerFactory.getLogger(EventLoggingListener.class);
  @EventListener
  public void handleEvent(EventNotification notification){

    logger.info("Event detected " +notification.event());
  }
}
