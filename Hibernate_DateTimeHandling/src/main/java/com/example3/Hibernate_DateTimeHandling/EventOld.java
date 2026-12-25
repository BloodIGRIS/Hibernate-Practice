//package com.example3.Hibernate_DateTimeHandling;
//
//import jakarta.persistence.*;
//
//import jakarta.persistence.GeneratedValue;
//
//import java.util.Date;
//
//@Entity
//public class EventOld {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Temporal(TemporalType.DATE)
//    private Date eventDate;
//
//    @Temporal(TemporalType.TIME)
//    private Date eventTime;
//
//    @Temporal(TemporalType.TIMESTAMP)
//    private Date eventTimestamp;
//
//    // Getters and Setters
//    public Long getId() {
//        return id;
//    }
//
//    public void setId(Long id) {
//        this.id = id;
//    }
//
//    public Date getEventDate() {
//        return eventDate;
//    }
//
//    public void setEventDate(Date eventDate) {
//        this.eventDate = eventDate;
//    }
//
//    public Date getEventTime() {
//        return eventTime;
//    }
//
//    public void setEventTime(Date eventTime) {
//        this.eventTime = eventTime;
//    }
//
//    public Date getEventTimestamp() {
//        return eventTimestamp;
//    }
//
//    public void setEventTimestamp(Date eventTimestamp) {
//        this.eventTimestamp = eventTimestamp;
//    }
//}
//
