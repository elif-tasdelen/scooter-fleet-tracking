package com.internship.scooterfleet.dto;

import java.time.Instant;

public record ScooterResponse(String id, Instant lastUpdate, double latitude, double longitude, int battery, double speed) {
}