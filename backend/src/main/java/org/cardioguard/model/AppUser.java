package org.cardioguard.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(nullable=false,unique=true) private String email;
    @Column(length=24) private String phone;
    @Column(nullable=false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
    private Integer age;
    private String conditionName;
    @Column(nullable=false) private Instant createdAt=Instant.now();
    protected AppUser() {}
    public AppUser(String name,String email,String password,Role role){this(name,email,null,password,role);}
    public AppUser(String name,String email,String phone,String password,Role role){this.name=name;this.email=email.toLowerCase();this.phone=phone;this.password=password;this.role=role;}
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;} public String getEmail(){return email;} public String getPhone(){return phone;} public String getPassword(){return password;} public Role getRole(){return role;} public Integer getAge(){return age;} public void setAge(Integer v){age=v;} public String getConditionName(){return conditionName;} public void setConditionName(String v){conditionName=v;} public Instant getCreatedAt(){return createdAt;}
}
