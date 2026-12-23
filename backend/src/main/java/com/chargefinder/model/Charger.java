package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="chargers")
public class Charger {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long stationId;
 @Column(nullable=false) public String label;
 @Column(nullable=false) public String connector;
 public int powerKw;
 @Column(precision=10,scale=2,nullable=false) public BigDecimal rate;
 public String status="AVAILABLE";
 public Instant updatedAt=Instant.now();
}
