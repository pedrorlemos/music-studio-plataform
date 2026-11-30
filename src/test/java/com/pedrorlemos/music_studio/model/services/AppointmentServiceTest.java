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
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
    private Appointment appointmentWithId(long id, int startHour, int endHour) {
        Appointment appointment = appointment(startHour, endHour);
        ReflectionTestUtils.setField(appointment, "id", id);
        return appointment;
    }

    private LocalDateTime at(int hour) {
        return LocalDateTime.of(2026, 10, 30, hour, 0);
    }

    @Test
    void updateAppointmentThrowsWhenIdDoesNotExist() {
        when(appointmentRepository.existsById(99L)).thenReturn(false);

        assertThrows(AppointmentNotFoundException.class,
                () -> appointmentService.updateAppointment(99L, AppointmentType.GUITAR_LESSON, at(10), at(12), ""));
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void updateAppointmentAllowsChangingOnlyTheDescription() {
        Appointment existing = appointmentWithId(1L, 10, 12);
        when(appointmentRepository.existsById(1L)).thenReturn(true);
        when(appointmentRepository.findAll()).thenReturn(List.of(existing));
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(appointmentRepository.save(existing)).thenReturn(existing);

        Appointment result = appointmentService.updateAppointment(1L, AppointmentType.GUITAR_LESSON, at(10), at(12), "Nova descrição");

        assertEquals("Nova descrição", result.getDescription());
    }

    @Test
    void updateAppointmentAllowsMovingToANonOverlappingTime() {
        Appointment existing = appointmentWithId(1L, 10, 12);
        when(appointmentRepository.existsById(1L)).thenReturn(true);
        when(appointmentRepository.findAll()).thenReturn(List.of(existing));
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(appointmentRepository.save(existing)).thenReturn(existing);

        Appointment result = appointmentService.updateAppointment(1L, AppointmentType.GUITAR_LESSON, at(13), at(15), "");

        assertEquals(at(13), result.getStartTime());
        assertEquals(at(15), result.getEndTime());
    }

    @Test
    void updateAppointmentThrowsWhenNewTimeConflictsWithAnotherAppointment() {
        Appointment existing = appointmentWithId(1L, 10, 12);
        Appointment other = appointmentWithId(2L, 13, 15);
        when(appointmentRepository.existsById(1L)).thenReturn(true);
        when(appointmentRepository.findAll()).thenReturn(List.of(existing, other));

        assertThrows(AppointmentConflictException.class,
                () -> appointmentService.updateAppointment(1L, AppointmentType.GUITAR_LESSON, at(14), at(16), ""));
        verify(appointmentRepository, never()).save(any());
    }
}