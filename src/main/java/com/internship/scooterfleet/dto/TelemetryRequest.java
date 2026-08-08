package com.internship.scooterfleet.dto;

import java.time.Instant;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TelemetryRequest( 
  @NotBlank String scooterId,
  @NotNull Instant timestamp, 
  @Min(0) @Max(100) int batteryLevel ,
  @Min(0) double speed,
  double latitude, 
  double longitude) {


}