package com.internship.scooterfleet.service.detection;
import java.util.HashMap;
import java.util.Optional;

import com.internship.scooterfleet.entity.EventType;
import org.springframework.stereotype.Service;
import com.internship.scooterfleet.entity.Event;
import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.entity.Scooter;
import java.util.Map;
@Service
public class LowBatteryDetector implements RuleDetector {
 
  @Override
  public Optional<Event> detect (TelemetryRequest request, Scooter scooter) {
    if(request.batteryLevel() < 15) {
      Boolean isActive = lowBatteryActive.get(request.scooterId());
      boolean shouldTriggerLowBattery = (isActive== null) || (isActive == false);
      if(shouldTriggerLowBattery){
        Event event = new Event();
        event.setScooter(scooter);
        event.setType(EventType.LOW_BATTERY);
        event.setDescription("Low battery detected for scooter " + scooter.getScooterId() + ": " + request.batteryLevel() + "%");
        event.setTimestamp(request.timestamp());
        lowBatteryActive.put(request.scooterId(), true);
        return Optional.of(event);
      }

    }
    return Optional.empty();

}
private final Map<String,Boolean> lowBatteryActive = new HashMap<>();

}
