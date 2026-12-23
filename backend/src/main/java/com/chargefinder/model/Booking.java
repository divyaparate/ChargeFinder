package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long userId;
 @Column(nullable=false) public Long stationId;
 @Column(nullable=false) public Long chargerId;
 @Column(nullable=false) public Long vehicleId;
 @Column(nullable=false) public Instant startsAt;
 @Column(nullable=false) public Instant endsAt;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 public String status="RESERVED";
 @Column(precision=10,scale=2) public BigDecimal energyKwh;
 @Column(precision=10,scale=2) public BigDecimal rate;
 @Column(precision=10,scale=2) public BigDecimal amount;
 @Column(unique=true,nullable=false) public String code;
 public boolean reminded=false;
}
