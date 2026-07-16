package com.srp.repository;

import com.srp.model.MaintenanceTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MaintenanceTeamRepository extends JpaRepository<MaintenanceTeam, Long> {
    Optional<MaintenanceTeam> findByCategory(String category);
}
