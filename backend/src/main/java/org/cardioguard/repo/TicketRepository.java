package org.cardioguard.repo;
import org.cardioguard.model.MaintenanceTicket;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface TicketRepository extends JpaRepository<MaintenanceTicket,Long>{List<MaintenanceTicket> findAllByOrderByCreatedAtDesc();}
