package com.srp.repository;

import com.srp.model.ComplaintLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintLogRepository extends JpaRepository<ComplaintLog, Long> {
    List<ComplaintLog> findByComplaintIdOrderByCreatedAtAsc(Long complaintId);
}
