package com.smarthospital.service;

import com.smarthospital.dao.DepartmentDAO;
import com.smarthospital.daoimpl.DepartmentDAOImpl;
import com.smarthospital.entity.Department;

import java.util.List;

/**
 * Business logic for hospital departments.
 */
public class DepartmentService {

    private final DepartmentDAO departmentDAO = new DepartmentDAOImpl();

    public List<Department> getAllDepartments() {
        return departmentDAO.findAll();
    }

    public Department getDepartment(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Department id is missing.");
        }
        Department department = departmentDAO.findById(id);
        if (department == null) {
            throw new IllegalArgumentException("Department not found.");
        }
        return department;
    }

    public Department createDepartment(Department department) {
        validate(department, null);
        department.setId(null);
        department.setDoctors(null);
        return departmentDAO.save(department);
    }

    public Department updateDepartment(Department department) {
        if (department.getId() == null) {
            throw new IllegalArgumentException("Department id is missing.");
        }
        validate(department, department.getId());
        Department existing = departmentDAO.findById(department.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Department not found.");
        }
        existing.setCode(department.getCode().trim());
        existing.setName(department.getName().trim());
        existing.setDescription(clean(department.getDescription()));
        existing.setLocation(clean(department.getLocation()));
        existing.setPhone(clean(department.getPhone()));
        return departmentDAO.update(existing);
    }

    public void deleteDepartment(Long id) {
        Department department = getDepartment(id);
        if (departmentDAO.hasDoctors(id)) {
            throw new IllegalStateException("Cannot delete " + department.getName()
                    + " because doctors are assigned to it. Move those doctors first.");
        }
        departmentDAO.delete(id);
    }

    private void validate(Department department, Long currentId) {
        if (department == null) {
            throw new IllegalArgumentException("Department details are missing.");
        }
        String name = clean(department.getName());
        String code = clean(department.getCode());
        if (name == null) {
            throw new IllegalArgumentException("Department name is required.");
        }
        if (code == null) {
            throw new IllegalArgumentException("Department code is required (e.g. CARD, NEUR).");
        }
        department.setName(name);
        department.setCode(code.toUpperCase());
        for (Department other : departmentDAO.findAll()) {
            if (currentId != null && other.getId().equals(currentId)) {
                continue;
            }
            if (other.getName().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("A department named '" + name + "' already exists.");
            }
            if (other.getCode().equalsIgnoreCase(code)) {
                throw new IllegalArgumentException("Department code '" + code.toUpperCase() + "' is already used.");
            }
        }
        if (department.getPhone() != null && !department.getPhone().isBlank()
                && !department.getPhone().trim().matches("^[0-9+\\- ]{7,15}$")) {
            throw new IllegalArgumentException("Please enter a valid department phone number.");
        }
    }

    private String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
