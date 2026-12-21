package org.cardioguard.config;

import org.cardioguard.model.*;import org.cardioguard.repo.*;import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;import org.springframework.security.crypto.password.PasswordEncoder;import java.time.*;
@Configuration public class DemoData{
 @Bean CommandLineRunner seed(UserRepository users,AppointmentRepository appointments,TicketRepository tickets,PasswordEncoder passwords){return args->{
  AppUser patient=users.findByEmailIgnoreCase("patient@cardioguard.demo").orElseGet(()->users.save(new AppUser("Sarah Johnson","patient@cardioguard.demo",passwords.encode("demo1234"),Role.PATIENT)));
  AppUser doctor=users.findByEmailIgnoreCase("doctor@cardioguard.demo").orElseGet(()->users.save(new AppUser("Dr. Maya Chen","doctor@cardioguard.demo",passwords.encode("demo1234"),Role.CARDIOLOGIST)));
  users.findByEmailIgnoreCase("admin@cardioguard.demo").orElseGet(()->users.save(new AppUser("Alex Morgan","admin@cardioguard.demo",passwords.encode("demo1234"),Role.ADMIN)));
  if(appointments.count()==0){appointments.save(new Appointment(patient,doctor,LocalDate.now().plusDays(3),LocalTime.of(9,30),"Follow-up consultation"));appointments.save(new Appointment(patient,doctor,LocalDate.now().plusDays(7),LocalTime.of(11,0),"ECG review"));}
  if(tickets.count()==0){tickets.save(new MaintenanceTicket("ECG machine calibration","Cardiology · Room 204","High","Biomedical team",doctor));tickets.save(new MaintenanceTicket("Patient monitor display","ICU · Bed 08","Medium","Biomedical team",doctor));tickets.save(new MaintenanceTicket("Defibrillator battery check","Emergency · Bay 3","Low","Biomedical team",doctor));}
 };}
}
