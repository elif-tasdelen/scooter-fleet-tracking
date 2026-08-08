package com.internship.scooterfleet.service.detection;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.entity.Scooter;

import com.internship.scooterfleet.entity.Event;

public class LowBatteryDetectorTest {
  @Test
  void lowBatteryTriggersEventWhenBelow15(){

    LowBatteryDetector detector = new LowBatteryDetector();
    TelemetryRequest request = new TelemetryRequest("SC-9999", Instant.now(), 10, 20.0, 41.0, 29.0);
    
    Scooter scooter = new Scooter();
    Optional<Event> result = detector.detect(request, scooter);
    assertTrue(result.isPresent());
  }

  @Test
  void lowBatteryDoesNotTriggerWhenAbove15(){

    LowBatteryDetector detector = new LowBatteryDetector();
     Scooter scooter = new Scooter();
    TelemetryRequest request = new TelemetryRequest("SC-9999", Instant.now(), 50, 20.0, 41.0, 29.0);
    Optional<Event> result = detector.detect(request, scooter);
    assertFalse(result.isPresent());
  }

}
