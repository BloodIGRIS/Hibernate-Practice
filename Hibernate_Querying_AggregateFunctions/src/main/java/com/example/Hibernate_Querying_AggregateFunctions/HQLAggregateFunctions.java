package com.example.Hibernate_Querying_AggregateFunctions;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HQLAggregateFunctions {

    public static void main(String[] args) {

        // Create SessionFactory and Session
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Employee.class)
                .buildSessionFactory();

        Session session;
        session = factory.openSession();
        session.beginTransaction();

        try {

            // Start a transaction
            // Count the number of employees
            String hqlCount = "SELECT COUNT(e) FROM Employee e";
            Long count = (Long) session.createQuery(hqlCount).uniqueResult();
            System.out.println("Total employees: " + count);

            // Find the highest salary
            String hqlMax = "SELECT MAX(e.salary) FROM Employee e";
            Double maxSalary = (Double) session.createQuery(hqlMax).uniqueResult();
            System.out.println("Highest salary: " + maxSalary);

            // Find the lowest salary
            String hqlMin = "SELECT MIN(e.salary) FROM Employee e";
            Double minSalary = (Double) session.createQuery(hqlMin).uniqueResult();
            System.out.println("Lowest salary: " + minSalary);

            // Calculate the total salary
            String hqlSum = "SELECT SUM(e.salary) FROM Employee e";
            Double totalSalary = (Double) session.createQuery(hqlSum).uniqueResult();
            System.out.println("Total salary: " + totalSalary);

            // Calculate the average salary
            String hqlAvg = "SELECT AVG(e.salary) FROM Employee e";
            Double avgSalary = (Double) session.createQuery(hqlAvg).uniqueResult();
            System.out.println("Average salary: " + avgSalary);

            // Commit the transaction
            session.getTransaction().commit();

        } finally {
            factory.close();
        }
    }
}
