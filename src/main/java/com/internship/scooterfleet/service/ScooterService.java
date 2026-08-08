package com.internship.scooterfleet.service;
import org.springframework.stereotype.Service;
import com.internship.scooterfleet.entity.Scooter;
import com.internship.scooterfleet.dto.DistanceResponse;
import com.internship.scooterfleet.dto.ScooterResponse;
import com.internship.scooterfleet.exception.ScooterNotFoundException;
import com.internship.scooterfleet.repository.ScooterRepository;


@Service
public class ScooterService {
 
  private final ScooterRepository scooterRepository;

  public ScooterService(ScooterRepository scooterRepository){
    this.scooterRepository=scooterRepository;
  }

  public ScooterResponse getScooter(String scooterId){
    Scooter scooter = scooterRepository.findByScooterId(scooterId).orElseThrow(() -> new ScooterNotFoundException(scooterId));
    return new ScooterResponse(scooter.getScooterId(), scooter.getTimestamp(), scooter.getLatitude(), scooter.getLongitude(), scooter.getBatteryLevel(), scooter.getSpeed());
  }

  public DistanceResponse getDistance(String scooterId){
    Scooter scooter = scooterRepository.findByScooterId(scooterId)
    .orElseThrow(() -> new ScooterNotFoundException(scooterId));
    return new DistanceResponse(scooterId, scooter.getTotalDistanceKm());
  }
}
