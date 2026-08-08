package com.internship.scooterfleet.dto;

public record StatisticsResponse(long activeScooters, long lowBatteryScooters, long overspeedEvents, long regionEntries, double totalDistanceKm) {
}