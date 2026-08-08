package com.internship.scooterfleet.service.detection;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Optional;
import java.util.Map;
import org.springframework.stereotype.Service;
import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.entity.Event;
import com.internship.scooterfleet.entity.EventType;
import com.internship.scooterfleet.entity.Scooter;

@Service
public class OverspeedDetector implements RuleDetector {
  @Override 
  public Optional<Event> detect(TelemetryRequest request, Scooter scooter){

    if(request.speed() > 35){

      Instant lastOverspeed = lastOverspeedTime.get(request.scooterId());
      boolean isNewOverspeedEvent = (lastOverspeed == null) || Duration.between(lastOverspeed, request.timestamp()).toSeconds() >= 30;
      if( isNewOverspeedEvent){
        Event event = new Event();
        event.setScooter(scooter);
        event.setType(EventType.OVERSPEED);
        event.setDescription("Overspeed detected for scooter " + scooter.getScooterId() + ": " + request.speed() + " km/h");
        event.setTimestamp(request.timestamp());
        lastOverspeedTime.put(request.scooterId(), request.timestamp());
        return Optional.of(event);
      }

    }
return Optional.empty();

  }

  private final Map<String,Instant> lastOverspeedTime = new HashMap<>();
}
