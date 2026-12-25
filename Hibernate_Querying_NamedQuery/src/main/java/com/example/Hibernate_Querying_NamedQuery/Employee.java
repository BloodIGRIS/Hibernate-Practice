package com.example.Hibernate_Querying_NamedQuery;

import javax.persistence.*;

@NamedQuery(
    name = "findAllEmployees",
    query = "FROM Employee"
)

@NamedQuery(
    name = "findEmployeeByDepartment",
    query = "FROM Employee WHERE department = :department"
)

@Entity
@Table(name = "Employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String department;
    private double salary;

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }
}