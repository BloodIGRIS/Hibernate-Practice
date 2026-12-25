package com.example.Hibernate_Search_Demo;

import javax.persistence.*;

import org.hibernate.search.mapper.pojo.mapping.definition.annotation.*;

@Entity
@Indexed // Enables indexing
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @FullTextField
    private String title;

    @FullTextField
    private String description;

    // Getters and setters
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
