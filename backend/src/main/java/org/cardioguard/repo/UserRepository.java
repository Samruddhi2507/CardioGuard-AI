package org.cardioguard.repo;
import org.cardioguard.model.*;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface UserRepository extends JpaRepository<AppUser,Long>{Optional<AppUser> findByEmailIgnoreCase(String email);List<AppUser> findByRole(Role role);}
