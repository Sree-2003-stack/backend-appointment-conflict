package com.healthcare.appointments.api;

import com.healthcare.appointments.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class AppointmentController {
    private final AppointmentService service;
    public AppointmentController(AppointmentService service) { this.service = service; }
    @PostMapping("/events")
    public ResponseEntity<DecisionResponse> postEvent(@Valid @RequestBody BookingEventRequest request) {
        DecisionResponse result = service.ingest(request);
        return ResponseEntity.status("rejected".equals(result.decision()) ? HttpStatus.CONFLICT : HttpStatus.OK).body(result);
    }
    @GetMapping("/state/{version}")
    public StateResponse state(@PathVariable long version) { return service.stateAt(version); }
}
