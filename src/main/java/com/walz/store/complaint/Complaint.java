package com.walz.store.complaint;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_complaints")
public class Complaint {
 @Id
 @GeneratedValue(strategy = GenerationType.IDENTITY)
 private Long id;

 @Column(nullable = false, length = 3000)
 private String message;

 @Column(nullable = false)
 private LocalDateTime createdAt = LocalDateTime.now();

 protected Complaint() {}

 public Complaint(String message) { this.message = message; }
 public Long getId() { return id; }
 public String getMessage() { return message; }
 public LocalDateTime getCreatedAt() { return createdAt; }
}
