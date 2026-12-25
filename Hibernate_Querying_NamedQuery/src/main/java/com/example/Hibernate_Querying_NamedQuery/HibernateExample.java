package com.example.Hibernate_Querying_NamedQuery;

import java.util.List;

import org.hibernate.*;
import org.hibernate.cfg.Configuration;

public class HibernateExample {

    public static void main(String[] args) {

        // Load configuration and build session factory
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();

        // Open session
        Session session = factory.openSession();

        // Begin transaction
        Transaction transaction = session.beginTransaction();

        // **Using Named Queries**
        System.out.println("Using Named Queries:");

        // 1. Find all employees
        Query query1 = session.getNamedQuery("findAllEmployees");

        List<Employee> employees = query1.list();

        employees.forEach(
            e -> System.out.println(
                "Employee: " + e.getName() +
                ", Department: " + e.getDepartment()
            )
        );

        // 2. Find employees by department
        Query query2 = session.getNamedQuery("findEmployeeByDepartment");

        query2.setParameter("department", "Science");

        List<Employee> itEmployees = query2.list();

        itEmployees.forEach(
            e -> System.out.println("IT Employee: " + e.getName())
        );

        // Commit transaction
        transaction.commit();

        // Close session and factory
        session.close();
        factory.close();
    }
}