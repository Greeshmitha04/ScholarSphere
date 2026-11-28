package com.scholarsphere.usageservice;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="usage_events")
public class UsageEventEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String userId;
 @Column(nullable=false) private String contentId;
 @Column(nullable=false,length=80) private String action;
 @Column(nullable=false) private Instant timestamp;
 protected UsageEventEntity(){}
 public UsageEventEntity(String userId,String contentId,String action){this.userId=userId;this.contentId=contentId;this.action=action;this.timestamp=Instant.now();}
 public Long getId(){return id;} public String getUserId(){return userId;} public String getContentId(){return contentId;} public String getAction(){return action;} public Instant getTimestamp(){return timestamp;}
}
