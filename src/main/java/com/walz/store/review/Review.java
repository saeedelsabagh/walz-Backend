package com.walz.store.review;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="customer_reviews")
public class Review {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank @Column(nullable=false,length=120) private String customerName;
 @NotBlank @Column(nullable=false,length=120) private String governorate;
 @NotBlank @Column(nullable=false,length=1500) private String content;
 @Min(1) @Max(5) private int rating=5;
 private boolean published=true;
 private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;}
 public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
 public String getGovernorate(){return governorate;} public void setGovernorate(String v){governorate=v;}
 public String getContent(){return content;} public void setContent(String v){content=v;}
 public int getRating(){return rating;} public void setRating(int v){rating=v;}
 public boolean isPublished(){return published;} public void setPublished(boolean v){published=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
