package com.example.Hibernate_StoredProcedure;

import javax.persistence.*;
@Entity
@Table(name = "employee")
@NamedQuery(
    name = "Employee.findByDepartment",
    query = "FROM Employee e WHERE e.department = :dept"
)
@NamedStoredProcedureQuery(
    name = "Employee.getById",
    procedureName = "get_employee_by_id",
    parameters = {
        @StoredProcedureParameter(mode = ParameterMode.IN, name = "empId", type = Integer.class)
    },
    resultClasses = Employee.class
)
public class Employee {
    @Id
    private int id;
    private String name;
    private String department;
    // Constructors
    public Employee() {}
    public Employee(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }
    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    @Override
    public String toString() {
        return id + " - " + name + " - " + department;
    }
}