package com.internship.scooterfleet.exception;

public class InvalidRegionException extends RuntimeException{

    public InvalidRegionException(String message){
        super(message);
    }
}