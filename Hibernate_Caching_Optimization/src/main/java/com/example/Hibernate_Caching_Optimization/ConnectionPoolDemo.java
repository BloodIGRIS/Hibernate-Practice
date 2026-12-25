package com.example.Hibernate_Caching_Optimization;

import org.hibernate.Session;

public class ConnectionPoolDemo {

    public static void main(String[] args) {

        for (int i = 1; i <= 5; i++) {

            Session session = HibernateUtil.getFactory().openSession();

            Employee emp = session.get(Employee.class, 1);

            System.out.println("Request " + i + ": " + emp.getName());

            session.close();
        }
    }
}
