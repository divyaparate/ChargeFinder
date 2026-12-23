package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="notices")
public class Notice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long userId;
 @Column(length=1000) public String message;
 public boolean seen=false;
 public Instant createdAt=Instant.now();
}
