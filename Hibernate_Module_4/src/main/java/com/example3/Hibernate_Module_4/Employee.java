package com.example3.Hibernate_Module_4;

import javax.persistence.*;

import org.hibernate.annotations.NaturalId;

@Entity
@Table(name = "Employee_Data")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int empId;

    @Column(name = "EmployeeName")
    private String empName;

    @NaturalId
    @Column(
        name = "EmployeeEmailId",
        unique = true,
        nullable = false
    )
    private String empEmailId;

    // Getters and Setters

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public String getEmpEmailId() {
        return empEmailId;
    }

    public void setEmpEmailId(String empEmailId) {
        this.empEmailId = empEmailId;
    }
}