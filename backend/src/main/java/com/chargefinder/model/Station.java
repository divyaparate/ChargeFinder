package com.chargefinder.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity @Table(name="stations")
public class Station {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Long ownerId;
 @Column(nullable=false) public String name;
 @Column(nullable=false) public String city;
 @Column(nullable=false) public String address;
 @Column(length=1500) public String description;
 public double latitude;
 public double longitude;
 public String amenities;
 public String image;
 public String status="PENDING";
 public boolean reservable=true;
 public Instant updatedAt=Instant.now();
}
