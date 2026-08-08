package com.internship.scooterfleet.service;


import com.internship.scooterfleet.dto.TelemetryRequest;

import com.internship.scooterfleet.entity.Scooter;
import com.internship.scooterfleet.event.EventNotification;

import java.util.Optional;
import com.internship.scooterfleet.entity.Event;

import com.internship.scooterfleet.repository.ScooterRepository;
import com.internship.scooterfleet.service.detection.LowBatteryDetector;
import com.internship.scooterfleet.service.detection.OverspeedDetector;
import com.internship.scooterfleet.service.detection.RegionEntryDetector;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;




// Gelen telemetriyi işleyen ana Service
@Service
public class TelemetryService {


    private final ScooterRepository scooterRepository;
    private final LowBatteryDetector lowBatteryDetector;
    private final OverspeedDetector overspeedDetector;
    private final RegionEntryDetector regionEntryDetector;
    private final ApplicationEventPublisher eventPublisher;

    
   

    public TelemetryService(ScooterRepository scooterRepository, LowBatteryDetector lowBatteryDetector, OverspeedDetector overspeedDetector, RegionEntryDetector regionEntryDetector, ApplicationEventPublisher eventPublisher) {
        this.scooterRepository = scooterRepository;
        this.lowBatteryDetector = lowBatteryDetector;
        this.overspeedDetector = overspeedDetector;
        this.regionEntryDetector = regionEntryDetector;
        this.eventPublisher = eventPublisher;
    }

    public void processTelemetry(TelemetryRequest request) {

        //Scooter'ı bul veya oluştur, güncelle 

        Scooter scooter = scooterRepository.findByScooterId(request.scooterId()).orElse(new Scooter());

        scooter.setScooterId(request.scooterId());
        scooter.setBatteryLevel(request.batteryLevel());
        scooter.setSpeed(request.speed());
        if (scooter.getId() != null) {
            double distanceKm = DistanceCalculator.calculateDistanceKm(
            scooter.getLatitude(), scooter.getLongitude(),
            request.latitude(), request.longitude());
            
    scooter.setTotalDistanceKm(scooter.getTotalDistanceKm() + distanceKm);
}
        scooter.setLatitude(request.latitude());
        scooter.setLongitude(request.longitude());
        scooter.setTimestamp(request.timestamp());

        scooterRepository.save(scooter);

    Optional<Event> lowBatteryResult = lowBatteryDetector.detect(request, scooter);
    lowBatteryResult.ifPresent(event -> eventPublisher.publishEvent(new EventNotification(event)));

    Optional<Event> overspeedResult = overspeedDetector.detect(request, scooter);
    overspeedResult.ifPresent(event -> eventPublisher.publishEvent(new EventNotification(event)));

    Optional<Event> regionResult = regionEntryDetector.detect(request, scooter);
    regionResult.ifPresent(event -> eventPublisher.publishEvent(new EventNotification(event)));
      
    }
}