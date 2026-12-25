////confusing
//
//package com.example3.Hibernate_DateTimeHandling;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//
//import org.hibernate.Session;
//import org.hibernate.SessionFactory;
//import org.hibernate.cfg.Configuration;
//
//public class Main {
//
//    public static void main(String[] args) {
//
//        // Create SessionFactory
//        SessionFactory factory = new Configuration()
//                .configure("hibernate.cfg.xml")
//                .addAnnotatedClass(EventOld.class)
//                .buildSessionFactory();
//
//        // Open a session
//
//        // try with resources jdk 1.9
//        try (factory; Session session = factory.getCurrentSession()) {
//
//            // Create a new Event
//            EventOld eo = new EventOld();
//            eo.setEventName("Conference");
//            eo.setEventDate(LocalDate.now());
//            eo.setEventTime(LocalTime.now());
//            eo.setEventTimestamp(LocalDateTime.now());
//
//            // Start a transaction
//            session.beginTransaction();
//
//            // Save the Event
//            session.save(e);
//
//            // Commit the transaction
//            session.getTransaction().commit();
//
//            System.out.println("Event saved successfully!");
//        }
//    }
//}
