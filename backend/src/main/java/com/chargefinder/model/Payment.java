package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="payments")
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(unique=true,nullable=false) public Long bookingId;
 @Column(nullable=false) public Long userId;
 @Column(precision=10,scale=2) public BigDecimal amount;
 public String reference;
 public String status="PAID";
 public String method="DEMO";
 public Instant createdAt=Instant.now();
}
