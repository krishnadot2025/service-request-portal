package com.srp.repository;

import com.srp.model.Complaint;
import com.srp.model.MaintenanceTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findBySubmitterId(Long submitterId);

    List<Complaint> findBySubmitterDepartmentId(Long departmentId);

    List<Complaint> findByAssignedTeamId(Long teamId);

    List<Complaint> findByStatus(Complaint.Status status);

    List<Complaint> findByPriority(Complaint.Priority priority);

    @Query("SELECT c FROM Complaint c WHERE c.escalated = false AND c.dueAt < :now AND c.status NOT IN ('RESOLVED', 'CLOSED')")
    List<Complaint> findOverdueComplaints(@Param("now") LocalDateTime now);

    @Query("SELECT c.status, COUNT(c) FROM Complaint c GROUP BY c.status")
    List<Object[]> countByStatus();

    @Query("SELECT c.category, COUNT(c) FROM Complaint c GROUP BY c.category")
    List<Object[]> countByCategory();

    @Query("SELECT c.submitter.department.name, COUNT(c) FROM Complaint c WHERE c.submitter.department IS NOT NULL GROUP BY c.submitter.department.name")
    List<Object[]> countByDepartment();

    @Query("SELECT c.assignedTeam.name, COUNT(c) FROM Complaint c WHERE c.assignedTeam IS NOT NULL AND c.status IN :statuses GROUP BY c.assignedTeam.name")
    List<Object[]> teamPerformance(@Param("statuses") List<Complaint.Status> statuses);

    long countByStatus(Complaint.Status status);

    long countByEscalatedTrue();
}
