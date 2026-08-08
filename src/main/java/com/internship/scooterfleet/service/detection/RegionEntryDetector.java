package com.internship.scooterfleet.service.detection;


import java.time.Duration;
import java.util.HashMap;
import java.util.Optional;
import java.time.Instant;
import java.util.Map;
import com.internship.scooterfleet.model.Region;
import org.springframework.stereotype.Service;
import com.internship.scooterfleet.entity.Event;
import com.internship.scooterfleet.entity.EventType;
import com.internship.scooterfleet.config.RegionLoader;
import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.entity.Scooter;
import com.internship.scooterfleet.service.DistanceCalculator;
@Service
public class RegionEntryDetector implements RuleDetector {
 

  private final RegionLoader regionLoader;

  public RegionEntryDetector( RegionLoader regionLoader){
   
    this.regionLoader = regionLoader;
    
  }
  @Override
  public Optional<Event> detect(TelemetryRequest request, Scooter scooter){
    
    for(Region region : regionLoader.getRegions()){

      double distanceKm = DistanceCalculator.calculateDistanceKm(request.latitude(),request.longitude(),region.latitude() , region.longitude());
      double distanceMeters = distanceKm * 1000;
      if (distanceMeters <= 100) {
        
        String dedupKey = request.scooterId() + "_" + region.name();
        Instant lastEntry = lastRegionEntryTime.get(dedupKey);
        
        boolean isNewEntry = (lastEntry ==null) || Duration.between(lastEntry, request.timestamp()).toMinutes() >= 2;
        
        if(isNewEntry) {
          Event event = new Event();
          event.setScooter(scooter);
          event.setType(EventType.REGION_ENTRY);
          event.setDescription(scooter.getScooterId() + " has entered the region: " + region.name());
          event.setTimestamp(request.timestamp());
          
          lastRegionEntryTime.put(dedupKey,request.timestamp());
          return Optional.of(event);
        }
      }
    }
      return Optional.empty();
      

  }
private final Map<String,Instant> lastRegionEntryTime = new HashMap<>();

}
 