package com.internship.scooterfleet.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.internship.scooterfleet.dto.StatisticsResponse;
import com.internship.scooterfleet.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;



@RestController
@RequestMapping("/api/v1")
public class StatisticsController {
  private final StatisticsService statisticsService;
  public StatisticsController(StatisticsService statisticsService){
    this.statisticsService =statisticsService;
  }

  @GetMapping("/statistics")
  public StatisticsResponse getStatistics() {
      return statisticsService.getStatistics();
  }
  
}
