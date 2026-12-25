package com.smarthospital.dao;

import com.smarthospital.entity.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentDAO {

    Appointment save(Appointment appointment);

    Appointment update(Appointment appointment);

    Appointment findById(Long id);

    void delete(Long id);

    List<Appointment> findAll();

    /** HQL search by patient/doctor/reason keyword, status and exact date. */
    List<Appointment> search(String keyword, String status, LocalDate date);

    List<Appointment> findByPatient(Long patientId);

    List<Appointment> findByDoctor(Long doctorId);

    /** Next scheduled appointments starting from today. */
    List<Appointment> findUpcoming(int limit);

    long count();

    /** True if the doctor already has a non-cancelled appointment at that date and time. */
    boolean hasConflict(Long doctorId, LocalDate date, LocalTime time, Long excludeAppointmentId);
}
