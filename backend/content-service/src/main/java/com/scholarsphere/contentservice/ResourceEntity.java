package com.scholarsphere.contentservice;

import jakarta.persistence.*;

@Entity
@Table(name = "resources")
public class ResourceEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 250) private String title;
    @Column(nullable = false, length = 80) private String type;
    @Column(nullable = false, length = 2000) private String link;
    @Column(length = 2000) private String description;

    protected ResourceEntity() {}
    public ResourceEntity(String title, String type, String link, String description) { this.title=title; this.type=type; this.link=link; this.description=description; }
    public Long getId(){return id;} public String getTitle(){return title;} public String getType(){return type;} public String getLink(){return link;} public String getDescription(){return description;}
    public void update(String title,String type,String link,String description){this.title=title;this.type=type;this.link=link;this.description=description;}
}
