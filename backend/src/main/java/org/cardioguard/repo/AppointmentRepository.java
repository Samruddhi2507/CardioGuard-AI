package org.cardioguard.repo;
import org.cardioguard.model.*;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface AppointmentRepository extends JpaRepository<Appointment,Long>{List<Appointment> findByPatientIdOrderByDateAscTimeAsc(Long id);List<Appointment> findByCardiologistIdOrderByDateAscTimeAsc(Long id);}
