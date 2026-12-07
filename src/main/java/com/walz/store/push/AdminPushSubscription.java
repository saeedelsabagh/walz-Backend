package com.walz.store.push;

import jakarta.persistence.*;

@Entity
@Table(name = "admin_push_subscriptions")
public class AdminPushSubscription {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(nullable = false, unique = true, length = 2000) private String endpoint;
 @Column(nullable = false, length = 500) private String p256dh;
 @Column(nullable = false, length = 200) private String auth;
 protected AdminPushSubscription() {}
 public AdminPushSubscription(String endpoint, String p256dh, String auth) { this.endpoint=endpoint; this.p256dh=p256dh; this.auth=auth; }
 public void updateKeys(String p256dh,String auth){this.p256dh=p256dh;this.auth=auth;}
 public Long getId(){return id;} public String getEndpoint(){return endpoint;} public String getP256dh(){return p256dh;} public String getAuth(){return auth;}
}
