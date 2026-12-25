package com.example2.Hibernate_Example_2;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Hello world!
 *
 */
public class Main 
{
    public static void main( String[] args ) {
    	
    	EntityManagerFactory emf = Persistence.createEntityManagerFactory("my-persistence-unit");
    	EntityManager em = emf.createEntityManager();    	
    	em.getTransaction().begin();
    	
    	User u = new User();
    	u.setUserName("Parth");
    	u.setUserEmail("Parth@gmail.com");
    	
    	em.persist(u);
    	em.getTransaction().commit();
    	em.close();
    	emf.close();
    	
    	System.out.println("Data Inserted via Entity Manager");

    }
}
