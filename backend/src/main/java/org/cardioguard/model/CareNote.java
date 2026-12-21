package org.cardioguard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="care_notes")
public class CareNote {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser patient;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser author;
    @Column(nullable=false) private String type;
    @Column(nullable=false,length=4000) private String text;
    private Instant createdAt=Instant.now();
    protected CareNote(){}
    public CareNote(AppUser p,AppUser a,String t,String x){patient=p;author=a;type=t;text=x;}
    public Long getId(){return id;} public AppUser getPatient(){return patient;} public AppUser getAuthor(){return author;} public String getType(){return type;} public String getText(){return text;} public Instant getCreatedAt(){return createdAt;}
}
