package com.internship.scooterfleet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class DistanceCalculatorTest {
  
  @Test
  void calculateDistanceCorrectly(){
    
    double result = DistanceCalculator.calculateDistanceKm(41.0, 29.0, 41.1, 29.1);
  
    assertEquals(13.927, result , 0.01);
  }
  @Test
  void distanceBetweenSamePointIsZero(){
    double result = DistanceCalculator.calculateDistanceKm(41.0, 29.0, 41.0, 29.0);
    assertEquals(0.0,result , 0.0001);
  }
}
