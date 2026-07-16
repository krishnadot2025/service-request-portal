package com.srp.service;

import com.srp.model.Complaint;
import com.srp.model.Notification;
import com.srp.model.User;
import com.srp.repository.ComplaintRepository;
import com.srp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EscalationService {

    private static final Logger logger = LoggerFactory.getLogger(EscalationService.class);

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Scheduled(fixedRateString = "${app.escalation.interval}")
    @Transactional
    public void checkEscalations() {
        List<Complaint> overdue = complaintRepository.findOverdueComplaints(LocalDateTime.now());
        logger.info("Escalation check: {} overdue complaints found", overdue.size());

        for (Complaint complaint : overdue) {
            complaint.setEscalated(true);
            complaintRepository.save(complaint);

            String message = String.format(
                "🚨 ESCALATED: Complaint #%d '%s' is overdue! Priority: %s",
                complaint.getId(), complaint.getTitle(), complaint.getPriority()
            );

            // Notify all admins
            List<User> admins = userRepository.findByRole(User.Role.ADMIN);
            for (User admin : admins) {
                notificationService.createNotification(admin, message, "ESCALATED", complaint);
            }

            // Notify HOD if submitter has a department
            if (complaint.getSubmitter().getDepartment() != null &&
                complaint.getSubmitter().getDepartment().getHodUser() != null) {
                notificationService.createNotification(
                    complaint.getSubmitter().getDepartment().getHodUser(),
                    message, "ESCALATED", complaint
                );
            }
        }
    }
}
