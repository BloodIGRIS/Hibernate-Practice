package com.example.Hibernate_Caching_Optimization;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class SecondLevelCacheDemo {

    public static void main(String[] args) {

        // First Session
        Session session1 = HibernateUtil.getFactory().openSession();

        Transaction tx1 = session1.beginTransaction();

        Employee emp1 = session1.get(Employee.class, 1);

        System.out.println("Session 1: " + emp1.getName());

        tx1.commit();
        session1.close();

        // Second Session
        Session session2 = HibernateUtil.getFactory().openSession();

        Transaction tx2 = session2.beginTransaction();

        Employee emp2 = session2.get(Employee.class, 1);

        System.out.println("Session 2: " + emp2.getName());

        tx2.commit();
        session2.close();
    }
}
