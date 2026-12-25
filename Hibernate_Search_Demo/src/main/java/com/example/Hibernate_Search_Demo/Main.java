package com.example.Hibernate_Search_Demo;

import org.hibernate.Session;
import org.hibernate.search.mapper.orm.Search;
import org.hibernate.search.mapper.orm.session.SearchSession;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Session session = HibernateUtil.getSessionFactory().openSession();

        // Insert books
        session.beginTransaction();

        Book book1 = new Book();
        book1.setTitle("Java Basics");
        book1.setDescription("Learn Java programming");

        Book book2 = new Book();
        book2.setTitle("Hibernate Guide");
        book2.setDescription("Master ORM with Hibernate");

        Book book3 = new Book();
        book3.setTitle("Advanced Java");
        book3.setDescription("Deep dive into Java internals");

        session.persist(book1);
        session.persist(book2);
        session.persist(book3);

        session.getTransaction().commit();

        // Search
        session.beginTransaction();
        SearchSession searchSession = Search.session(session);

        
//        Example 1
//        List<Book> hits = searchSession.search(Book.class)
//                .where(f -> f.match()
//                        .fields("title", "description")
//                        .matching("java"))
//                .fetchHits(10);
//
//        System.out.println("Search results for 'java':");
//        for (Book book : hits) {
//            System.out.println(book.getTitle() + " - " + book.getDescription());
//        }
        
//*********************************************************************************************        
//        Part 1: Fuzzy Search (Handles Typos Like “vaa” → “Java”)
        List<Book> fuzzyHits = searchSession.search(Book.class)
        			.where(f -> f.match()
        					.fields("title", "description")
        					.matching("vaa")           // Typo: 'vaa' instead of 'java'
        					.fuzzy(2))                  // Allow up to 2 edit distances
        			.fetchHits(10);

        System.out.println("Fuzzy Search results for 'vaa':");
        for (Book book : fuzzyHits) {
        	System.out.println(book.getTitle() + " - " + book.getDescription());
    	  }
        
//***********************************************************************************************        
//        Part 2: Autocomplete (Prefix Search)
//        To simulate autocomplete, you can use a .wildcard() query or .simpleQueryString().
//        List<Book> autoHits = searchSession.search(Book.class)
//        		.where(f -> f.wildcard()
//        				.fields("title")
//            		.matching("jav*"))   // Matches anything starting with "jav"
//        		.fetchHits(10);
//
//        System.out.println("Autocomplete results for 'jav':");
//        for (Book book : autoHits) {
//        		System.out.println(book.getTitle());
//        }

//************************************************************************************************* 
//        Part 3: Switch from Lucene to Elasticsearch
//        Hibernate Search 6+ supports Elasticsearch backend out of the box.
        

        session.getTransaction().commit();
        session.close();
        HibernateUtil.getSessionFactory().close();
    }
}

