package com.pedrorlemos.music_studio.controllers.dto;

import com.pedrorlemos.music_studio.model.entities.AppointmentType;

import java.time.LocalDateTime;

public record AppointmentRequest(
    AppointmentType appointmentType,
    LocalDateTime startTime,
    LocalDateTime endTime,
    String description ) {
}
