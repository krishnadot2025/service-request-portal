package com.srp.service;

import com.srp.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnalyticsService {

    @Autowired
    private ComplaintRepository complaintRepository;

    public Map<String, Object> getOverview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("total", complaintRepository.count());
        data.put("submitted", complaintRepository.countByStatus(com.srp.model.Complaint.Status.SUBMITTED));
        data.put("assigned", complaintRepository.countByStatus(com.srp.model.Complaint.Status.ASSIGNED));
        data.put("inProgress", complaintRepository.countByStatus(com.srp.model.Complaint.Status.IN_PROGRESS));
        data.put("resolved", complaintRepository.countByStatus(com.srp.model.Complaint.Status.RESOLVED));
        data.put("closed", complaintRepository.countByStatus(com.srp.model.Complaint.Status.CLOSED));
        data.put("escalated", complaintRepository.countByEscalatedTrue());
        return data;
    }

    public List<Map<String, Object>> getByStatus() {
        return toMapList(complaintRepository.countByStatus(), "status", "count");
    }

    public List<Map<String, Object>> getByCategory() {
        return toMapList(complaintRepository.countByCategory(), "category", "count");
    }

    public List<Map<String, Object>> getByDepartment() {
        return toMapList(complaintRepository.countByDepartment(), "department", "count");
    }

    public List<Map<String, Object>> getTeamPerformance() {
        List<Object[]> rows = complaintRepository.teamPerformance(
            java.util.Arrays.asList(com.srp.model.Complaint.Status.RESOLVED, com.srp.model.Complaint.Status.CLOSED));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("team", row[0]);
            m.put("resolved", row[1]);
            m.put("avgHours", 0);
            result.add(m);
        }
        return result;
    }

    private List<Map<String, Object>> toMapList(List<Object[]> rows, String key1, String key2) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put(key1, row[0]);
            m.put(key2, row[1]);
            result.add(m);
        }
        return result;
    }
}
