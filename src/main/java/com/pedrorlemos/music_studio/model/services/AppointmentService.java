package com.pedrorlemos.music_studio.model.services;

import com.pedrorlemos.music_studio.model.entities.Appointment;
import com.pedrorlemos.music_studio.model.repositories.AppointmentRepository;
import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentConflictException;
import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }


    public Appointment addAppointment(Appointment newAppointment) {
        for (Appointment appointment : appointmentRepository.findAll()) {
            if (appointment.overlaps(newAppointment)) {
                throw new AppointmentConflictException("Horário ocupado");
            }
        }
        return appointmentRepository.save(newAppointment);

    }

    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new AppointmentNotFoundException("Agendamento não encontrado");
        }
        appointmentRepository.deleteById(id);
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }


}
