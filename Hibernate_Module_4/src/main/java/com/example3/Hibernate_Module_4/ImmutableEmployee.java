package com.example3.Hibernate_Module_4;


import org.hibernate.annotations.Immutable;

import javax.persistence.*;


@Entity
@Immutable // Deletion and updates are not allowed
@Table(name = "ImmutableEmployeeDetails")
public class ImmutableEmployee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private double salary;

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getSalary() {
        return salary;
    }

    // Parameterized Constructor
    public ImmutableEmployee(int id, String name, double salary) {
    		this.id = id;
     	this.name = name;
        this.salary = salary;
    }
    
    public ImmutableEmployee( String name, double salary) {
		
    		this.name = name;
    		this.salary = salary;
   }

    // Default Constructor
    public ImmutableEmployee() {
    }
}
