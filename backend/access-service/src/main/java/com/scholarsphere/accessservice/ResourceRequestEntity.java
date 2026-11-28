package com.scholarsphere.accessservice;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="resource_requests")
public class ResourceRequestEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String userId;
    @Column(nullable=false,length=250) private String title;
    @Column(length=2000) private String reason;
    @Column(nullable=false,length=30) private String status;
    @Column(nullable=false) private Instant createdAt;
    protected ResourceRequestEntity() {}
    public ResourceRequestEntity(String userId,String title,String reason,String status){this.userId=userId;this.title=title;this.reason=reason;this.status=status;this.createdAt=Instant.now();}
    public Long getId(){return id;} public String getUserId(){return userId;} public String getTitle(){return title;} public String getReason(){return reason;} public String getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public void setStatus(String status){this.status=status;}
}
