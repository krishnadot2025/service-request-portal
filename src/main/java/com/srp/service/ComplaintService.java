package com.srp.service;

import com.srp.dto.ComplaintRequest;
import com.srp.model.*;
import com.srp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ComplaintService {

    @Autowired private ComplaintRepository complaintRepository;
    @Autowired private ComplaintLogRepository logRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PriorityEngine priorityEngine;
    @Autowired private AutoAssignService autoAssignService;
    @Autowired private NotificationService notificationService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional
    public Complaint submit(ComplaintRequest req, Long submitterId, MultipartFile file) throws IOException {
        User submitter = userRepository.findById(submitterId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Calculate priority and due date
        Complaint.Priority priority = priorityEngine.calculate(req.getTitle(), req.getDescription(), req.getLocation());
        LocalDateTime dueAt = priorityEngine.calculateDueAt(priority);

        // Handle file upload
        String evidencePath = null;
        if (file != null && !file.isEmpty()) {
            Files.createDirectories(Paths.get(uploadDir));
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path dest = Paths.get(uploadDir, filename);
            Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
            evidencePath = filename;
        }

        // Auto-assign team
        MaintenanceTeam assignedTeam = autoAssignService.assignTeam(req.getCategory()).orElse(null);

        Complaint.Status initialStatus = (assignedTeam != null) ? Complaint.Status.ASSIGNED : Complaint.Status.SUBMITTED;

        Complaint complaint = Complaint.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .category(req.getCategory())
                .location(req.getLocation())
                .priority(priority)
                .status(initialStatus)
                .submitter(submitter)
                .assignedTeam(assignedTeam)
                .evidencePath(evidencePath)
                .dueAt(dueAt)
                .build();

        complaint = complaintRepository.save(complaint);

        // Log creation
        createLog(complaint, submitter, null, initialStatus.name(), "Complaint submitted");

        // Notify admins and HOD
        notifyAdminsAndHod(submitter, complaint,
            "New complaint #" + complaint.getId() + ": " + complaint.getTitle() + " [" + priority + "]",
            "NEW_COMPLAINT");

        return complaint;
    }

    @Transactional
    public Complaint updateStatus(Long complaintId, String newStatusStr, String note, Long updaterId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        User updater = userRepository.findById(updaterId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Complaint.Status oldStatus = complaint.getStatus();
        Complaint.Status newStatus = Complaint.Status.valueOf(newStatusStr);

        complaint.setStatus(newStatus);
        if (newStatus == Complaint.Status.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }
        complaint = complaintRepository.save(complaint);

        createLog(complaint, updater, oldStatus.name(), newStatus.name(), note);

        // Notify submitter
        String msg = String.format("Complaint #%d '%s' status changed: %s → %s",
                complaint.getId(), complaint.getTitle(), oldStatus, newStatus);
        notificationService.createNotification(complaint.getSubmitter(), msg, "STATUS_CHANGED", complaint);
        notifyAdminsAndHod(complaint.getSubmitter(), complaint, msg, "STATUS_CHANGED");

        return complaint;
    }

    @Transactional
    public Complaint assignTeam(Long complaintId, Long teamId, Long adminId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String oldTeam = complaint.getAssignedTeam() != null ? complaint.getAssignedTeam().getName() : "Unassigned";

        com.srp.model.MaintenanceTeam team = new com.srp.model.MaintenanceTeam();
        team.setId(teamId);
        complaint.setAssignedTeam(team);
        if (complaint.getStatus() == Complaint.Status.SUBMITTED || complaint.getStatus() == Complaint.Status.VERIFIED) {
            complaint.setStatus(Complaint.Status.ASSIGNED);
        }
        complaint = complaintRepository.save(complaint);

        createLog(complaint, admin, oldTeam, "Assigned to team #" + teamId, "Manual assignment by admin");

        String msg = "Complaint #" + complaint.getId() + " assigned to maintenance team";
        notificationService.createNotification(complaint.getSubmitter(), msg, "ASSIGNED", complaint);

        return complaint;
    }

    public List<Complaint> getAll() {
        return complaintRepository.findAll();
    }

    public List<Complaint> getBySubmitter(Long userId) {
        return complaintRepository.findBySubmitterId(userId);
    }

    public List<Complaint> getByDepartment(Long deptId) {
        return complaintRepository.findBySubmitterDepartmentId(deptId);
    }

    public List<Complaint> getByTeam(Long teamId) {
        return complaintRepository.findByAssignedTeamId(teamId);
    }

    public Optional<Complaint> getById(Long id) {
        return complaintRepository.findById(id);
    }

    public List<ComplaintLog> getLogs(Long complaintId) {
        return logRepository.findByComplaintIdOrderByCreatedAtAsc(complaintId);
    }

    private void createLog(Complaint complaint, User changedBy, String oldStatus, String newStatus, String note) {
        ComplaintLog log = ComplaintLog.builder()
                .complaint(complaint)
                .changedBy(changedBy)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .note(note)
                .build();
        logRepository.save(log);
    }

    private void notifyAdminsAndHod(User submitter, Complaint complaint, String message, String type) {
        List<User> admins = userRepository.findByRole(User.Role.ADMIN);
        for (User admin : admins) {
            if (!admin.getId().equals(submitter.getId())) {
                notificationService.createNotification(admin, message, type, complaint);
            }
        }
        if (submitter.getDepartment() != null && submitter.getDepartment().getHodUser() != null) {
            User hod = submitter.getDepartment().getHodUser();
            if (!hod.getId().equals(submitter.getId())) {
                notificationService.createNotification(hod, message, type, complaint);
            }
        }
    }
}
