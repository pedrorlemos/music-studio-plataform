package com.pedrorlemos.music_studio.model.services;

import com.pedrorlemos.music_studio.model.entities.Appointment;
import com.pedrorlemos.music_studio.model.entities.AppointmentType;
import com.pedrorlemos.music_studio.model.repositories.AppointmentRepository;
import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentConflictException;
import com.pedrorlemos.music_studio.model.services.exceptions.AppointmentNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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

    public Appointment updateAppointment (Long id, AppointmentType appointmentType, LocalDateTime startTime, LocalDateTime endTime, String description){
        if (!appointmentRepository.existsById(id)) {
            throw new AppointmentNotFoundException("Agendamento não encontrado");
        }
        Appointment newAppointment =  new Appointment(appointmentType, startTime, endTime, description);
        for (Appointment appointment : appointmentRepository.findAll()) {
            if (appointment.overlaps(newAppointment)) {
                if(appointment.getId().equals(id)) {
                    continue;
                }
                throw new AppointmentConflictException("Horário ocupado");
            }
        }
        Appointment existing = appointmentRepository.findById(id).get();
        existing.update(appointmentType, startTime, endTime, description);
        return appointmentRepository.save(existing);
    }


}
