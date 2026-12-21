package org.cardioguard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="medical_reports")
public class MedicalReport {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) private AppUser patient;
    @Column(nullable=false) private String fileName;
    @Column(nullable=false) private String contentType;
    @Column(nullable=false) private long fileSize;
    @Lob @Column(nullable=false) private byte[] data;
    private Instant uploadedAt=Instant.now();
    protected MedicalReport(){}
    public MedicalReport(AppUser p,String n,String c,byte[] d){patient=p;fileName=n;contentType=c;data=d;fileSize=d.length;}
    public Long getId(){return id;} public AppUser getPatient(){return patient;} public String getFileName(){return fileName;} public String getContentType(){return contentType;} public long getFileSize(){return fileSize;} public byte[] getData(){return data;} public Instant getUploadedAt(){return uploadedAt;}
}
