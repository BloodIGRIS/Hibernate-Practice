package com.example.Hibernate_StoredProcedure;


import org.hibernate.Session;
import org.hibernate.Transaction;
import javax.persistence.StoredProcedureQuery;
import java.util.List;
public class Main {
    public static void main(String[] args) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        // 1. Drop procedure if exists
        session.createNativeQuery("DROP PROCEDURE IF EXISTS get_employee_by_id").executeUpdate();
        // 2. Create procedure dynamically
        String createProcedure =
                "CREATE PROCEDURE get_employee_by_id(IN empId INT)\n" +
                "BEGIN\n" +
                "   SELECT * FROM employee WHERE id = empId;\n" +
                "END";
        session.createNativeQuery(createProcedure).executeUpdate();
        System.out.println("Stored Procedure Created!");
        // 3. Run Named Query
        List<Employee> itEmployees = session.createNamedQuery("Employee.findByDepartment", Employee.class)
                .setParameter("dept", "IT")
                .getResultList();
        System.out.println("Employees in IT Department:");
        for (Employee emp : itEmployees) {
            System.out.println(emp);
        }
        // 4. Run Stored Procedure
        StoredProcedureQuery storedProcedure = session.createNamedStoredProcedureQuery("Employee.getById");
        storedProcedure.setParameter("empId", 1);
        Employee emp = (Employee) storedProcedure.getSingleResult();
        System.out.println("\nEmployee by Stored Procedure:");
        System.out.println(emp);
        tx.commit();
        session.close();
    }
}