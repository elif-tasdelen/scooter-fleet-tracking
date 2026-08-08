package com.internship.scooterfleet.controller;

import org.springframework.web.bind.annotation.RestController;

import com.internship.scooterfleet.dto.TelemetryRequest;
import com.internship.scooterfleet.service.TelemetryService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/v1")
public class TelemetryController  {
    private final TelemetryService telemetryService;
   public TelemetryController(TelemetryService telemetryService){
    this.telemetryService = telemetryService;
   }
   
  @PostMapping("/telemetry")
  public ResponseEntity<Void>  receiveTelemetry(@Valid @RequestBody TelemetryRequest request) {
    telemetryService.processTelemetry(request);  
    return ResponseEntity.ok().build();
      
  }
   
}



