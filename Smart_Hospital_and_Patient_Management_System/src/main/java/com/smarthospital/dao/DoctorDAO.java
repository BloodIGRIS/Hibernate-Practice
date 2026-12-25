package com.smarthospital.dao;

import com.smarthospital.entity.Doctor;
import com.smarthospital.entity.Specialization;

import java.util.Collection;
import java.util.List;

public interface DoctorDAO {

    Doctor save(Doctor doctor);

    Doctor update(Doctor doctor);

    Doctor findById(Long id);

    void delete(Long id);

    List<Doctor> findAll();

    /** HQL search with optional keyword, department and specialization filters. */
    List<Doctor> search(String keyword, Long departmentId, Long specializationId);

    List<Specialization> findAllSpecializations();

    List<Specialization> findSpecializationsByIds(Collection<Long> ids);

    long count();

    String nextDoctorCode();

    boolean hasAppointments(Long doctorId);
}
