package com.internship.scooterfleet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.internship.scooterfleet.entity.Event;
import com.internship.scooterfleet.entity.EventType;

public interface EventRepository extends JpaRepository<Event, Long> {

  List<Event> findByScooterId(String id);
  List<Event> findByType(EventType type);
  
} 