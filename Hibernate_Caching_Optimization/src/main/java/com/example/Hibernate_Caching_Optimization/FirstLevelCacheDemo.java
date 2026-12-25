package com.example.Hibernate_Caching_Optimization;

import org.hibernate.Session;

public class FirstLevelCacheDemo {

    public static void main(String[] args) {

        Session session = HibernateUtil.getFactory().openSession();

        // First database request
        Employee emp1 = session.get(Employee.class, 1);
        System.out.println("First Request: " + emp1.getName());

        // Second request for the same employee
        Employee emp2 = session.get(Employee.class, 1);
        System.out.println("Second Request: " + emp2.getName());

        session.close();
    }
}
