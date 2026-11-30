package com.pedrorlemos.music_studio.controllers;

import com.pedrorlemos.music_studio.controllers.dto.AppointmentRequest;
import com.pedrorlemos.music_studio.model.entities.Appointment;
import com.pedrorlemos.music_studio.model.services.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }
    @GetMapping
    public List<Appointment> findAll(){
        return appointmentService.findAll();
    }

    @PostMapping
    public ResponseEntity<Appointment> create(@RequestBody AppointmentRequest request) {
        Appointment appointment = new Appointment(
        request.appointmentType(),
        request.startTime(),
        request.endTime(),
        request.description());
        Appointment saved = appointmentService.addAppointment(appointment);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appointment> update(@PathVariable Long id, @RequestBody AppointmentRequest request) {
        Appointment updated = appointmentService.updateAppointment(id, request.appointmentType(), request.startTime(), request.endTime(), request.description());
        return ResponseEntity.ok(updated);
    }
}
