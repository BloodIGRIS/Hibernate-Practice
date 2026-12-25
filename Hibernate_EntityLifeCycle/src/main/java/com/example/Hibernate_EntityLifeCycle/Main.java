package com.example.Hibernate_EntityLifeCycle;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Persistence;

/**
 * Full Working Example :
 * 2.Entity Life Cycle and Operations
 * - Hibernate Entity Life Cycle
 * - Entity Lifecycle Events and Callbacks
 * - EntityManager `getReference()` vs `find()` APIs
 * - Checking Hibernate Entity Equality between Sessions
 * - Hibernate `save()`, `update()`, and `saveOrUpdate()`
 * - Hibernate `get()` vs `load()` methods
 * - Merging and Refreshing Entities
 *
 */
public class Main {

    // public static SessionFactory getSessionFactory() {
    //     Configuration cfg = new Configuration();
    //
    //     cfg.configure("hibernate.cfg.xml");
    //
    //     cfg.addAnnotatedClass(User.class);
    //
    //     return cfg.buildSessionFactory();
    // }

    public static void main(String[] args) {

        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction t = s.beginTransaction();

        // // ----------- INSERT save() -----------
//         User user = new User(); // Transient state
//         user.setName("Parth");
//         user.setEmail("parth@gmail.com");
//        
//         s.save(user); // Persistent state
//         System.out.println("Data Inserted");
//        
//         t.commit();
//         s.close(); //Detached state


        // ----------- UPDATE ---------------------------
//         User user = new User(); // Transient state
//         user.setId(1l);
//         Session updateSession = HibernateUtil.getSessionFactory().openSession();
//         Transaction updateTx = updateSession.beginTransaction();
//        
//         User existingUser = updateSession.get(User.class, user.getId()); // fetch existing
//         if (existingUser != null) {
//             existingUser.setName("Igris");
//             existingUser.setEmail("igris@gmail.com");
//             updateSession.update(existingUser);
//             System.out.println("Data Updated");
//         }
//         else
//         {
//             System.out.println("Id not found");
//         }
//        
//         updateTx.commit();
//         updateSession.close();


        // ----------- DELETE ---------------------------
//         User user = new User(); // Transient state
//         user.setId(1l);
//         Session deleteSession = HibernateUtil.getSessionFactory().openSession();
//        
//         Transaction deleteTx = deleteSession.beginTransaction();
//        
//         User deleteUser = deleteSession.get(User.class, user.getId()); // fetch for delete
//         if (deleteUser != null) {
//             deleteSession.delete(deleteUser); //remove state
//             System.out.println("Data Deleted");
//         }
//        
//         else
//         {
//             System.out.println("Id not found");
//         }
//        
//         deleteTx.commit();
//         deleteSession.close();

    


        // Checking Hibernate Entity Equality between Sessions

         SessionFactory factory = HibernateUtil.getSessionFactory();
         Session session1 = factory.openSession();
         User user1 = session1.get(User.class, 2);
         session1.close();
        
         Session session2 = factory.openSession();
         User user2 = session2.get(User.class, 2);
         session2.close();
        
         System.out.println(user1 == user2); // false ❌ (different objects in memory)
        
         System.out.println(user1.equals(user2)); // true ✅ (if equals() is properly overridden)


        // --- Entity Lifecycle Events and Callbacks (Callback Methods) ---

        // SessionFactory factory = HibernateUtil.getSessionFactory();
        // Session session = factory.openSession();
        // Transaction tx = session.beginTransaction();
        //
        // User user = new User();
        // user.setName("Dinesh");
        // user.setEmail("dinu@gmail.com");
        //
        // session.persist(user); // Triggers @PrePersist and @PostPersist
        // tx.commit();
        // session.close();
        //
        // Session session2 = factory.openSession();
        // Transaction tx2 = session2.beginTransaction();
        //
        // User existingUser = session2.get(User.class, user.getId());
        // Triggers @PostLoad
        //
        // existingUser.setName("DineshPooja");
        // session2.merge(existingUser);
        // Triggers @PreUpdate and @PostUpdate
        // tx2.commit();
        // session2.close();
        ////
        // Session session3 = factory.openSession();
        // Transaction tx3 = session3.beginTransaction();
        //
        // User userToDelete = session3.get(User.class, 1);
        //
        // session3.remove(userToDelete); // Triggers @PreRemove and @PostRemove
        // tx3.commit();
        // session3.close();

    }
}
