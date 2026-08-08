package com.internship.scooterfleet.service;

import org.springframework.stereotype.Service;

import com.internship.scooterfleet.dto.StatisticsResponse;
import com.internship.scooterfleet.entity.EventType;
import com.internship.scooterfleet.repository.EventRepository;
import com.internship.scooterfleet.repository.ScooterRepository;

@Service
public class StatisticsService {
  private final ScooterRepository scooterRepository;
  private final EventRepository eventRepository;

  public StatisticsService(ScooterRepository scooterRepository, EventRepository eventRepository){
    this.scooterRepository = scooterRepository;
    this.eventRepository = eventRepository;
  }

  public StatisticsResponse getStatistics(){
    long activeScooters = scooterRepository.count();
    long lowBatteryScooters = scooterRepository.findAll().stream().filter(scooter -> scooter.getBatteryLevel() < 15).count();
    long overspeedEvents = eventRepository.findAll().stream().filter(event-> event.getType() == EventType.OVERSPEED).count();
    long regionEntries = eventRepository.findAll().stream().filter(event -> event.getType() == EventType.REGION_ENTRY).count();
    double totalDistanceKm = scooterRepository.findAll().stream().mapToDouble(scooter -> scooter.getTotalDistanceKm()).sum();
    
    return new StatisticsResponse(activeScooters, lowBatteryScooters, overspeedEvents, regionEntries, totalDistanceKm);
  }
}
