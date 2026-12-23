package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="tickets")
public class Ticket {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long userId;
 public String subject;
 @Column(length=2000) public String message;
 @Column(length=2000) public String reply;
 public String status="OPEN";
 public Instant createdAt=Instant.now();
}
