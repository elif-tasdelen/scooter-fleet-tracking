package com.internship.scooterfleet.entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
@AllArgsConstructor
@NoArgsConstructor //contructor with no parameter
@Getter
@Setter
@Entity
public class Scooter {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant timestamp;
    private double latitude;
    private double longitude;
    private int batteryLevel;
    private double speed;
    @Column(unique = true)
    private String scooterId;
    private double totalDistanceKm;
} 