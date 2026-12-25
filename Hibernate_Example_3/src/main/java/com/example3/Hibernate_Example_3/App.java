package com.example3.Hibernate_Example_3;

import org.hibernate.Session;
import org.hibernate.Transaction;
/**
* Hello world!
*/
public class App {
 public static void main(String[] args) {
 // Step 1: Create a transient User

 //System.out.println("Classpath: " + System.getProperty("java.class.path"));
 User user = new User();
 user.setName("Parth");
 user.setEmail("parth@gmail.com");
 // Step 2: Open a session
 Session session = HibernateUtil.getSessionFactory().openSession();
 Transaction transaction = session.beginTransaction();
 // Step 3: Persist the User (Persistent State)
 session.save(user);
 transaction.commit();
 // Step 4: Detach the User
 session.evict(user);
 // Step 5: Load the User using `get()` (Immediate Fetch)
 User fetchedUser = session.get(User.class, user.getId()); // returns null if entity does'nt exist
 System.out.println("User fetched using get(): " + fetchedUser.getName());
 // Step 6: Load the User using `load()` (Lazy Fetch)
 User proxyUser = session.load(User.class, user.getId());// throws exception ObjectNotFoundException if entity does'nt exist
 System.out.println("User fetched using load(): " + proxyUser.getName());
 // Step 7: Update User (Detached to Persistent)
// transaction = session.beginTransaction();
//
//
// user.setName("John Updated");
// session.update(user);
// transaction.commit();

 // Step 8: Merge Detached User
// transaction = session.beginTransaction();
// user.setName("Igris");
// user.setEmail("updated.email@example.com");
// session.merge(user);
// transaction.commit();
//
// // Step 9: Refresh the User
// session.refresh(user);
//
// // Step 10: Delete the User
// transaction = session.beginTransaction();
// session.delete(user);
// transaction.commit();
 // Close the session
 session.close();
 HibernateUtil.getSessionFactory().close();
 }
}

