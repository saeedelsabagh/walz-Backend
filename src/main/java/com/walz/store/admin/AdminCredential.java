package com.walz.store.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="admin_credentials")
public class AdminCredential {
 @Id
 private Long id=1L;

 @Column(name="admin_key",nullable=false)
 private String adminKey;

 protected AdminCredential(){}

 public AdminCredential(String adminKey){this.adminKey=adminKey;}
 public Long getId(){return id;}
 public String getAdminKey(){return adminKey;}
 public void setAdminKey(String value){adminKey=value;}
}
