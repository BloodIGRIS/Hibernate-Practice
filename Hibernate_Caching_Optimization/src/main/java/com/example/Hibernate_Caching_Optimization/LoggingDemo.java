package com.example.Hibernate_Caching_Optimization;

import org.hibernate.Session;

public class LoggingDemo {

    public static void main(String[] args) {

        Session session = HibernateUtil.getFactory().openSession();

        Employee emp = session.get(Employee.class, 1);

        System.out.println("Employee Name: " + emp.getName());

        session.close();
    }
}