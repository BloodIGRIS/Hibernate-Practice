package com.smarthospital.dao;

import com.smarthospital.entity.Department;

import java.util.List;

public interface DepartmentDAO {

    Department save(Department department);

    Department update(Department department);

    Department findById(Long id);

    void delete(Long id);

    /** All departments with their doctors initialised. */
    List<Department> findAll();

    long count();

    boolean hasDoctors(Long departmentId);
}
