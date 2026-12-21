package org.cardioguard.repo;
import org.cardioguard.model.CareNote;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface CareNoteRepository extends JpaRepository<CareNote,Long>{List<CareNote> findByPatientIdOrderByCreatedAtDesc(Long patientId);}
