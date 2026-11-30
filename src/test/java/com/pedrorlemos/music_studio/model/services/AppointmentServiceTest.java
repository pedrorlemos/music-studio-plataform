package com.pedrorlemos.music_studio.model.services;

import com.pedrorlemos.music_studio.model.entities.Appointment;
import com.pedrorlemos.music_studio.model.entities.AppointmentType;
import com.pedrorlemos.music_studio.model.repositories.AppointmentRepository;
import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentConflictException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentNotFoundException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Appointment appointment(int startHour, int endHour) {
        return new Appointment(
                AppointmentType.GUITAR_LESSON,
                LocalDateTime.of(2026, 10, 30, startHour, 0),
                LocalDateTime.of(2026, 10, 30, endHour, 0),
                "");
    }

    @Test
    void addAppointmentSavesAndReturnsWhenThereAreNoAppointments() {
        Appointment newAppointment = appointment(10, 12);
        when(appointmentRepository.findAll()).thenReturn(List.of());
        when(appointmentRepository.save(newAppointment)).thenReturn(newAppointment);

        Appointment result = appointmentService.addAppointment(newAppointment);

        assertSame(newAppointment, result);
        verify(appointmentRepository).save(newAppointment);
    }

    @Test
    void addAppointmentThrowsAndDoesNotSaveConflictingAppointment() {
        when(appointmentRepository.findAll()).thenReturn(List.of(appointment(10, 12)));

        assertThrows(AppointmentConflictException.class,
                () -> appointmentService.addAppointment(appointment(11, 13)));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void addAppointmentSavesAppointmentThatOnlyTouches() {
        Appointment newAppointment = appointment(12, 14);
        when(appointmentRepository.findAll()).thenReturn(List.of(appointment(10, 12)));
        when(appointmentRepository.save(newAppointment)).thenReturn(newAppointment);

        Appointment result = appointmentService.addAppointment(newAppointment);

        assertSame(newAppointment, result);
        verify(appointmentRepository).save(newAppointment);
    }

    @Test
    void deleteAppointmentDeletesWhenIdExists() {
        when(appointmentRepository.existsById(1L)).thenReturn(true);

        appointmentService.deleteAppointment(1L);

        verify(appointmentRepository).deleteById(1L);
    }

    @Test
    void deleteAppointmentThrowsAndDoesNotDeleteWhenIdDoesNotExist() {
        when(appointmentRepository.existsById(999L)).thenReturn(false);

        assertThrows(AppointmentNotFoundException.class,
                () -> appointmentService.deleteAppointment(999L));
        verify(appointmentRepository, never()).deleteById(any());
    }
}