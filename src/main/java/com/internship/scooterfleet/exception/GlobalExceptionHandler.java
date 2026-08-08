package com.internship.scooterfleet.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.internship.scooterfleet.dto.ErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler  {

@ExceptionHandler(ScooterNotFoundException.class)
public ResponseEntity<ErrorResponse> handleScooterNotFound(ScooterNotFoundException ex) {
    ErrorResponse error = new ErrorResponse(ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
}

@ExceptionHandler(InvalidRegionException.class)
public ResponseEntity<ErrorResponse> handleInvalidRegion(InvalidRegionException ex) {
    ErrorResponse error = new ErrorResponse(ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
}

@ExceptionHandler(Exception.class)
public ResponseEntity<ErrorResponse> handleGeneral(Exception ex){
    ErrorResponse error = new ErrorResponse("Beklenmeyen bir hata oluştu. ");
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
}


}