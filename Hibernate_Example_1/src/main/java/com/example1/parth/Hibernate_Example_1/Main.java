package com.example1.parth.Hibernate_Example_1;

import org.hibernate.Session;
import org.hibernate.Transaction;

/**
 * Hello world!
 *
 */
//public class Main 
//{
//    public static void main( String[] args ) {    	
//    	System.out.println("Hello World...... Welcome To Hibernate");
//    }
//}

public class Main 
{
    public static void main( String[] args ) {   
    	
    	// Create a new student
    	Student student = new Student();
    	student.setName("Parth");
    	student.setAge(22);
    	
    	// Open session and begin transaction
    	Session session = HibernateUtil.getSessionFactory().openSession();
    	Transaction transaction = session.beginTransaction();
    	
    	// Save student
    	session.save(student);
    	transaction.commit();
    	
    	// Retrieve student
    //	transaction = session.beginTransaction();
    	Student retrievedStudent = session.get(Student.class, student.getId());
    	System.out.println("Retrieved Student: " + retrievedStudent.getName());
    	//transaction.commit();
    	
    	// Close session
    	session.close();
    	HibernateUtil.getSessionFactory().close();
    	System.out.println("Hibernate example completed successfully!");
    	
    	}

    	
    
}