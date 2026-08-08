package com.internship.scooterfleet.exception;

public class ScooterNotFoundException extends RuntimeException {

    public ScooterNotFoundException(String scooterId){
        super("Scooter bulunamadı: " + scooterId);
    }
}