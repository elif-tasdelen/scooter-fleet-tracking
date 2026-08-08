package com.internship.scooterfleet.service.detection;

import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.entity.Scooter;
import com.internship.scooterfleet.entity.Event;
import java.util.Optional;

public interface RuleDetector {

  Optional<Event> detect (TelemetryRequest request , Scooter scooter) ;

  
  
} 
