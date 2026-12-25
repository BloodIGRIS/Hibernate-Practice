package com.example.Hibernate_Caching_Optimization;

import org.hibernate.Session;

public class ConnectionValidationDemo {

    public static void main(String[] args) {

        Session session = HibernateUtil.getFactory().openSession();

        session.doWork(connection -> {

            if (connection.isValid(2)) {

                System.out.println("Database Connection is Valid");

            } else {

                System.out.println("Database Connection is Invalid");
            }

        });

        session.close();
    }
}