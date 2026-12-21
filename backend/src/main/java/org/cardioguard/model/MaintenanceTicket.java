package org.cardioguard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="maintenance_tickets")
public class MaintenanceTicket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false) private String room;
    @Column(nullable=false) private String priority="Medium";
    @Column(nullable=false) private String status="Open";
    private String assignee;
    @ManyToOne(fetch=FetchType.LAZY) private AppUser createdBy;
    private Instant createdAt=Instant.now();
    protected MaintenanceTicket(){}
    public MaintenanceTicket(String t,String r,String p,String a,AppUser by){title=t;room=r;priority=p;assignee=a;createdBy=by;}
    public Long getId(){return id;} public String getTitle(){return title;} public String getRoom(){return room;} public String getPriority(){return priority;} public String getStatus(){return status;} public void setStatus(String s){status=s;} public String getAssignee(){return assignee;} public Instant getCreatedAt(){return createdAt;}
}
