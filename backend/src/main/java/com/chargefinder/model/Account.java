package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="accounts")
public class Account {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=180) public String email;
 @Column(nullable=false) public String name;
 @Column(nullable=false) public String passwordHash;
 @Column(nullable=false) public String role;
 public boolean active=true;
 public Instant createdAt=Instant.now();
}
