package com.example.Hibernate_EntityLifeCycle;

import java.util.Objects;

import jakarta.persistence.*;

@Entity
@Table(name = "UserData")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Both the methods are used for checking session equality

     @Override
     public int hashCode() {
         return Objects.hash(id);
     }

    
     @Override
     public boolean equals(Object obj) {
         if (this == obj)
             return true;
         if (obj == null)
             return false;
         if (getClass() != obj.getClass())
             return false;
         User other = (User) obj;
         return Objects.equals(email, other.email)
                 && Objects.equals(id, other.id)
                 && Objects.equals(name, other.name);
     }
    
  


    // --- Entity Lifecycle Events and Callbacks (Callback Methods) ---

     @PrePersist
     public void prePersist() {
         System.out.println("[Callback] PrePersist: About to insert user: " + name);
     }

    
     @PostPersist
     public void postPersist() {
         System.out.println("[Callback] PostPersist: Inserted user: " + name);
     }

    
     @PreUpdate
     public void preUpdate() {
         System.out.println("[Callback] PreUpdate: About to update user: " + name);
     }

    
     @PostUpdate
     public void postUpdate() {
         System.out.println("[Callback] PostUpdate: Updated user: " + name);
     }

    
     @PreRemove
     public void preRemove() {
         System.out.println("[Callback] PreRemove: About to delete user: " + name);
     }

    
     @PostRemove
     public void postRemove() {
         System.out.println("[Callback] PostRemove: Deleted user: " + name);
     }

    
     @PostLoad
     public void postLoad() {
         System.out.println("[Callback] PostLoad: Loaded user: " + name);
     }

}