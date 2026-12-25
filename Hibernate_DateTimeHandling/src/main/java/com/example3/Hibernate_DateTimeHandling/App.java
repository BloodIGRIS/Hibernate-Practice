package com.example3.Hibernate_DateTimeHandling;

import java.time.*;

import org.hibernate.*;

public class App
{
    public static void main(String[] args)
    {

        Event e = new Event();

        e.setEventName("Lecture of Hibernate");

        e.setEventDate(LocalDate.now());
        e.setEventTime(LocalTime.now());
        e.setEventTimestamp(LocalDateTime.now());

        Session s = HibernateUtil.getSessionFactory().openSession();

        Transaction t = s.beginTransaction();

        s.save(e);

        System.out.println("Event create successfully");

        t.commit();
    }
}
