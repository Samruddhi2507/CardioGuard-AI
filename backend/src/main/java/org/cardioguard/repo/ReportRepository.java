package org.cardioguard.repo;
import org.cardioguard.model.MedicalReport;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface ReportRepository extends JpaRepository<MedicalReport,Long>{List<MedicalReport> findByPatientIdOrderByUploadedAtDesc(Long patientId);}
