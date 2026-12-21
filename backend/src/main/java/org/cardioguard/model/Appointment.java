package org.cardioguard.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Instant;

@Entity @Table(name="appointments")
public class Appointment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser patient;
    @ManyToOne(fetch=FetchType.LAZY) private AppUser cardiologist;
    @Column(nullable=false) private LocalDate date;
    @Column(nullable=false) private LocalTime time;
    @Column(nullable=false,length=300) private String reason;
    @Column(nullable=false) private String status="Pending";
    private Instant createdAt=Instant.now();
    protected Appointment(){}
    public Appointment(AppUser p,AppUser c,LocalDate d,LocalTime t,String r){patient=p;cardiologist=c;date=d;time=t;reason=r;}
    public Long getId(){return id;} public AppUser getPatient(){return patient;} public AppUser getCardiologist(){return cardiologist;} public LocalDate getDate(){return date;} public LocalTime getTime(){return time;} public String getReason(){return reason;} public String getStatus(){return status;} public void setStatus(String s){status=s;} public Instant getCreatedAt(){return createdAt;}
}
