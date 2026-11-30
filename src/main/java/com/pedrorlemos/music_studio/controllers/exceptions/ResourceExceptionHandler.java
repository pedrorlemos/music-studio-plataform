package com.pedrorlemos.music_studio.controllers.exceptions;

import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentConflictException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ResourceExceptionHandler {
    @ExceptionHandler(AppointmentConflictException.class)
    public ResponseEntity<StandardError> handleAppointmentConflictException(AppointmentConflictException e) {
        StandardError error = new StandardError(409, e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<StandardError> handleIllegalArgumentException(IllegalArgumentException e) {
        StandardError error = new StandardError(400, e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
