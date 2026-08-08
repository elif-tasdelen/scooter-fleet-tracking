package com.internship.scooterfleet.dto;


import java.time.Instant;
import com.internship.scooterfleet.entity.EventType;

public record EventResponse(String scooterId , EventType type,
     String description, Instant timestamp
) {
}