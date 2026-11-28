package com.scholarsphere.authservice;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="full_name",nullable=false) private String fullName;
 @Column(nullable=false,unique=true) private String email;
 @Column(name="password_hash",nullable=false) private String passwordHash;
 @Column(nullable=false) private String role;
 @Column(nullable=false) private boolean active=true;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 protected AppUser(){}
 public AppUser(String n,String e,String p,String r){fullName=n;email=e.toLowerCase();passwordHash=p;role=r;active=true;createdAt=Instant.now();}
 public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;} public String getRole(){return role;} public boolean isActive(){return active;} public Instant getCreatedAt(){return createdAt;} public void setActive(boolean a){active=a;}
}
