package com.internship.scooterfleet.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.internship.scooterfleet.dto.DistanceResponse;
import com.internship.scooterfleet.dto.ScooterResponse;
import com.internship.scooterfleet.service.ScooterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;





@RestController
@RequestMapping("/api/v1")
public class ScooterController {
  private final ScooterService scooterService;
  public ScooterController(ScooterService scooterService){
    this.scooterService = scooterService;
  }
@GetMapping("/scooters/{id}")
public ScooterResponse getScooter(@PathVariable String id) {
    return scooterService.getScooter(id);
}

 @GetMapping("/scooters/{id}/distance")
 public DistanceResponse getDistance(@PathVariable String id) {
     return scooterService.getDistance(id);
 }
 
  

}
