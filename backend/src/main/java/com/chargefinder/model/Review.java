package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="reviews")
public class Review {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public Long bookingId;
 @Column(nullable=false) public Long stationId;
 @Column(nullable=false) public Long userId;
 public int rating;
 @Column(length=1000) public String comment;
 public Instant createdAt=Instant.now();
}
