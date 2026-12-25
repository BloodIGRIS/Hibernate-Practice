package com.example3.Hibernate_Module_4;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class Main {

    public static void main(String[] args) {

        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction t = s.beginTransaction();

        // System.out.println("Success");

//         Employee e = new Employee();
//         e.setEmpName("Parth");
//         e.setEmpEmailId("Parth@gmail.com");
//
//         s.save(e);
//
//         System.out.println("Data inserted in table");


//         Retrieve Employee using ID
//         Employee retrievedData = s.get(Employee.class, 1);
//
//         System.out.println(
//                 retrievedData.getEmpName() + " " +
//                 retrievedData.getEmpEmailId()
//         );
//
//
        // Retrieve Employee using Natural ID
//         Employee ed = s.byNaturalId(Employee.class)
//                 .using("empEmailId", "payal@gmail.com")
//                 .load();
//
//         System.out.println(
//                 ed.getEmpName() + " " +
//                 ed.getEmpEmailId()
//         );


        // Insert ImmutableEmployee
//         ImmutableEmployee ie = new ImmutableEmployee("Parth", 7000000);
//
//         s.save(ie);
//
//         System.out.println("Data inserted in table");


        // If we remove @Immutable from class,
        // below code will update the value

        ImmutableEmployee ie1 =
                s.get(ImmutableEmployee.class, 2);
//
        if (ie1 != null) {
//
            System.out.println(
                    "Before update: " +
                    ie1.getId() + " " +
                    ie1.getName()
            );
////
////            // Create new immutable object
////            // with updated values and same ID
            ImmutableEmployee updated =
                    new ImmutableEmployee(
                            ie1.getId(),
                            "Igris",
                            900000
                    );

            // Merge new object
            s.merge(updated);
//
            System.out.println("Update submitted");
        }

        t.commit();
        s.close();
    }
}
