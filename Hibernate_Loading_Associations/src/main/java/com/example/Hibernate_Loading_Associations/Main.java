package com.example.Hibernate_Loading_Associations;

import com.example.Hibernate_Loading_Associations.*;
import com.example.Hibernate_Loading_Associations.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Arrays;

public class Main {

    public static void main(String[] args) {

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        // One-to-One Example
        Employee emp = new Employee();
        emp.setName("John Doe");

        Passport passport = new Passport();
        passport.setPassportNumber("A123456");

        emp.setPassport(passport);
        session.save(emp);

        // One-to-Many Example
        Project proj1 = new Project();
        proj1.setProjectName("AI Project");
        proj1.setEmployee(emp);

        Project proj2 = new Project();
        proj2.setProjectName("Blockchain Project");
        proj2.setEmployee(emp);

        emp.setProjects(Arrays.asList(proj1, proj2));

        session.save(proj1);
        session.save(proj2);

        // Many-to-Many Example
        Student s1 = new Student();
        s1.setName("Alice");

        Student s2 = new Student();
        s2.setName("Bob");

        Course c1 = new Course();
        c1.setCourseName("Java");

        Course c2 = new Course();
        c2.setCourseName("Python");

        s1.setCourses(Arrays.asList(c1, c2));
        s2.setCourses(Arrays.asList(c1));

        session.save(s1);
        session.save(s2);
        session.save(c1);
        session.save(c2);

        tx.commit();
        session.close();
    }
}
