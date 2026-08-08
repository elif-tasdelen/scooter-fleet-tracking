package com.internship.scooterfleet.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.internship.scooterfleet.entity.Scooter;



public interface ScooterRepository extends JpaRepository<Scooter,Long> {
   Optional<Scooter> findByScooterId(String scooterId);

}