package com.example3.Hibernate_Example_3;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Persistence;
/**
* Hello world!
*/
public class Main {
 public static void main(String[] args) {
 
	 Session s = HibernateUtil.getSessionFactory().openSession();
	 Transaction t = s.beginTransaction();
	 
	// ------------ INSERT save() ------------

//	 User user = new User();   // Transient state
//
//	 user.setName("Igris");
//	 user.setEmail("I@gmail.com");
//
//	 s.save(user);             // Persistent state
//	 System.out.println("Data Inserted");
//
//	 t.commit();
//	 s.close();                // Detached state
	 
	// ------------ UPDATE ------------

//	 User user = new User();   // Transient state
//	 user.setId(3l);
//
//	 Session updateSession = HibernateUtil.getSessionFactory().openSession();
//	 Transaction updateTx = updateSession.beginTransaction();
//
//	 User existingUser = updateSession.get(User.class, user.getId());   // fetch existing
//
//	 if (existingUser != null) {
//	     existingUser.setName("Luffy");
//	     existingUser.setEmail("Luffy@gmail.com");
//
//	     updateSession.update(existingUser);
//	     System.out.println("Data Updated");
//	 }
//
//	 updateTx.commit();
//	 updateSession.close();
	 
	// ------------ DELETE ------------

//	 User user = new User();   // Transient state
//	 user.setId(4l);
//
//	 Session deleteSession = HibernateUtil.getSessionFactory().openSession();
//
//	 Transaction deleteTx = deleteSession.beginTransaction();
//
//	 User deleteUser = deleteSession.get(User.class, user.getId());   // fetch for delete
//
//	 if (deleteUser != null) {
//	     deleteSession.delete(deleteUser);
//	     System.out.println("Data Deleted");
//	 }
//
//	 deleteTx.commit();
//	 deleteSession.close();
	 
	// ------------ SAVEORUPDATE ------------

//	 SessionFactory factory = HibernateUtil.getSessionFactory();
//
//	 // Step 1: Create new user (no ID yet)
//	 User user = new User();
//	 user.setName("Zoro");
//	 user.setEmail("z@gmail.com");
//
//	 // Step 2: Save (INSERT) using saveOrUpdate
//	 Session session1 = factory.openSession();
//	 Transaction tx1 = session1.beginTransaction();
//
//	 session1.saveOrUpdate(user);   // INSERT
//	 tx1.commit();
//	 session1.close();
//
//	 System.out.println("INSERT Done. Generated ID: " + user.getId());
//
//	 // Step 3: Modify the same user
//	 user.setId(4l);
//	 user.setName("Zoro");
//	 user.setEmail("Zoro@gmail.com");
//
//	 // Step 4: Update using saveOrUpdate
//	 Session session2 = factory.openSession();
//	 Transaction tx2 = session2.beginTransaction();
//
//	 session2.saveOrUpdate(user);   // UPDATE
//	 tx2.commit();
//	 session2.close();
//
//	 System.out.println("UPDATE Done for ID: " + user.getId());
//
//	 factory.close();

	 // Deprecated methods replacement methods after Hibernate version 6.0

	 // var - keyword
	 //var factory = HibernateUtil.getSessionFactory();
	 
	 
	// ---------- persist() demo (INSERT) ----------

//	 SessionFactory factory = HibernateUtil.getSessionFactory();
//	 //var factory = HibernateUtil.getSessionFactory();
//	 
//	 User user = new User();
//	 user.setName("ichigo");
//	 user.setEmail("ik@gmail.com");
//
//	 Session session1 = factory.openSession();
//	 Transaction tx1 = session1.beginTransaction();
//
//	 session1.persist(user);    // INSERT same as save(), after Hibernate 6.x
//	 tx1.commit();
//	 session1.close();
//
//	 System.out.println("User inserted with ID: " + user.getId());
	 
	 
	// ---------- merge() demo (UPDATE) ----------

//	 user.setId(81);
//	 user.setName("Sapna");
//	 user.setEmail("s@gmail.com");
//
//	 Session session2 = factory.openSession();
//	 Transaction tx2 = session2.beginTransaction();
//
//	 session2.merge(user);    // UPDATE
//
//	 tx2.commit();
//	 session2.close();
//
//	 System.out.println("User updated.");
	 
	 
	// ---------- remove() demo (DELETE) ----------

//	 SessionFactory factory = HibernateUtil.getSessionFactory();
//	 User user = new User();   // Transient state
//
//	 Session session3 = factory.openSession();
//	 Transaction tx3 = session3.beginTransaction();
//
//	 user.setId(6l);
//
//	 User userToDelete = session3.get(User.class, user.getId());
//
//	 if (userToDelete != null) {
//	     session3.remove(userToDelete);   // DELETE same as delete(), after Hibernate 6.x
//	     System.out.println("User deleted.");
//	 } else {
//	     System.out.println("User not found.");
//	 }
//
//	 tx3.commit();
//	 session3.close();
//
//	 factory.close();
	 
	 
	// find() and getReference()

	 EntityManagerFactory emf = Persistence.createEntityManagerFactory("my-persistence");
	 EntityManager em = emf.createEntityManager();

	 // ----- Step 1: Insert a new user -----

//	 em.getTransaction().begin();
//
//	 User u = new User();
//	 u.setName("Shree");
//	 u.setEmail("S@gmail.com");
//
//	 em.persist(u);
//
//	 em.getTransaction().commit();
//
//	 long id = u.getId();
//	 System.out.println("User inserted with ID: " + id);

	 // ----- Step 2: Fetch using find() -----

//	 System.out.println("\n--- Using find() ---");
//
//	 User foundUser = em.find(User.class, u.getId());
//
//	 if (foundUser != null) {
//	     System.out.println("Found user name: " + foundUser.getName());
//	 } else {
//	     System.out.println("User not found");
//	 }

	 // ----- Step 3: Fetch using getReference() -----

//	 System.out.println("\n--- Using getReference() ---");
//
//	 User refUser = em.getReference(User.class, 8);
//	 System.out.println("Reference user name: " + refUser.getName()); // Triggers DB hit

	 // ----- Step 4: Try getReference() with non-existing ID -----

//	 System.out.println("\n--- getReference() with wrong ID ---");
//
//	 try {
//	     User nonExisting = em.getReference(User.class, 9999); // Not in DB
//	     System.out.println(nonExisting.getName()); // Triggers EntityNotFoundException
//	 } catch (EntityNotFoundException e) {
//	     System.out.println("User with ID 9999 not found!");
//	 }

	 em.close();
	 emf.close();
	 
	 
//	 User user1 = s.get(User.class, 6);     // Immediate DB hit
//	 System.out.println(user1.getName());   // Safe if user1 is null
//
//	 User user2 = s.load(User.class, 6);    // No DB hit yet
//	 System.out.println(user2.getName());   // DB hit occurs now
//
//	 User user1 = s.get(User.class, 999);   // Returns null
//	 System.out.println(user1);             // Output: null
//
//	 User user2 = s.load(User.class, 999);  // Returns proxy
//	 System.out.println(user2.getName());   // Throws ObjectNotFoundException

	 
 }
}
