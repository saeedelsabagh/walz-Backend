package com.walz.store.analytics;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "site_visitors", uniqueConstraints = @UniqueConstraint(columnNames = "browser_id"))
public class SiteVisitor {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name = "browser_id", nullable = false, unique = true, length = 36) private String browserId;
 @Column(nullable = false) private LocalDateTime firstVisitedAt = LocalDateTime.now();
 protected SiteVisitor() {}
 public SiteVisitor(String browserId) { this.browserId=browserId; }
 public Long getId(){return id;}
 public String getBrowserId(){return browserId;}
 public LocalDateTime getFirstVisitedAt(){return firstVisitedAt;}
}
