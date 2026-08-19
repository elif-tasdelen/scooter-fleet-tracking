package com.internship.scooterfleet.service.detection;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.internship.scooterfleet.model.Region;
import com.internship.scooterfleet.model.RegionType;

import org.junit.jupiter.api.Test;

import com.internship.scooterfleet.config.RegionLoader;
import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.entity.Scooter;
import com.internship.scooterfleet.entity.Event;

public class RegionEntryDetectorTest {

  @Test
  void regionEntryTriggersEventWhenWithin100m(){

      Region testRegion = new Region("Test Region", RegionType.CHARGING,41.0,29.0);
      List<Region> regions = List.of(testRegion);
      RegionLoader mockRegionLoader = mock(RegionLoader.class);
      when(mockRegionLoader.getRegions()).thenReturn(regions);
      RegionEntryDetector detector = new RegionEntryDetector(mockRegionLoader);
      TelemetryRequest request = new TelemetryRequest("SC-9999", Instant.now(), 50, 30.0, 41.0, 29.0);
      Scooter scooter = new Scooter();
      Optional<Event> result = detector.detect(request, scooter);
      assertTrue(result.isPresent());

  }

  @Test
  void regionEntryDoesNotTriggerWhenFarAway(){
      Region testRegion = new Region("Test Region", RegionType.CHARGING,41.0,29.0);
      List<Region> regions = List.of(testRegion);
      RegionLoader mockRegionLoader = mock(RegionLoader.class);
      when(mockRegionLoader.getRegions()).thenReturn(regions);
      RegionEntryDetector detector = new RegionEntryDetector(mockRegionLoader);
      TelemetryRequest request = new TelemetryRequest("SC-9999", Instant.now(), 50, 30.0, 50.0, 50.0);
      Scooter scooter = new Scooter();
      Optional<Event> result = detector.detect(request, scooter);
      assertFalse(result.isPresent());
  }

}