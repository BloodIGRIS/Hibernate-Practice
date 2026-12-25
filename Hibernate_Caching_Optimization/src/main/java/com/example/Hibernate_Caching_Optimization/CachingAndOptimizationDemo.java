package com.example.Hibernate_Caching_Optimization;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class CachingAndOptimizationDemo {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Employee.class)
                .buildSessionFactory();

        try (Session session1 = factory.openSession()) {
            session1.beginTransaction();

            // First-Level Cache
            Employee emp1 = session1.get(Employee.class, 1); // Query hits DB
            Employee emp2 = session1.get(Employee.class, 1); // Fetched from cache

            System.out.println("First-Level Cache: " + (emp1 == emp2)); // true

            session1.getTransaction().commit();
        }

        try (Session session2 = factory.openSession()) {
            session2.beginTransaction();

            // Second-Level Cache
            Employee emp3 = session2.get(Employee.class, 1); // Fetched from second-level cache

            session2.getTransaction().commit();
        }

        factory.close();
    }
}
