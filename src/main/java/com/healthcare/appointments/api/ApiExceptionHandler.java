package com.healthcare.appointments.api;

import com.healthcare.appointments.service.AppointmentService.InvalidAppointmentException;
import com.healthcare.appointments.service.AppointmentService.StateNotFoundException;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({InvalidAppointmentException.class, MethodArgumentNotValidException.class})
    ResponseEntity<Map<String, String>> badRequest(Exception exception) { return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage())); }
    @ExceptionHandler(StateNotFoundException.class)
    ResponseEntity<Map<String, String>> notFound(StateNotFoundException exception) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", exception.getMessage())); }
}
