package com.srp.service;

import com.srp.dto.UserRequest;
import com.srp.model.*;
import com.srp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private MaintenanceTeamRepository teamRepository;
    @Autowired private ComplaintRepository complaintRepository;
    @Autowired private ComplaintLogRepository complaintLogRepository;
    @Autowired private NotificationRepository notificationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public List<User> getAll() { return userRepository.findAll(); }

    public Optional<User> getById(Long id) { return userRepository.findById(id); }

    public Optional<User> getByEmail(String email) { return userRepository.findByEmail(email); }

    @Transactional
    public User create(UserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(User.Role.valueOf(req.getRole()));

        if (req.getDepartmentId() != null) {
            departmentRepository.findById(req.getDepartmentId()).ifPresent(user::setDepartment);
        }
        if (req.getMaintenanceTeamId() != null) {
            teamRepository.findById(req.getMaintenanceTeamId()).ifPresent(user::setMaintenanceTeam);
        }
        User saved = userRepository.save(user);

        // If this user is a HOD, link them as HOD in their department
        if (saved.getRole() == User.Role.HOD && saved.getDepartment() != null) {
            Department dept = saved.getDepartment();
            dept.setHodUser(saved);
            departmentRepository.save(dept);
        }
        return saved;
    }

    @Transactional
    public User update(Long id, UserRequest req) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));

        // If this user was previously HOD of a department, clear that link
        if (user.getRole() == User.Role.HOD && user.getDepartment() != null) {
            Department oldDept = user.getDepartment();
            if (user.equals(oldDept.getHodUser())) {
                oldDept.setHodUser(null);
                departmentRepository.save(oldDept);
            }
        }

        if (req.getName() != null) user.setName(req.getName());
        if (req.getEmail() != null) user.setEmail(req.getEmail());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        if (req.getRole() != null) user.setRole(User.Role.valueOf(req.getRole()));
        if (req.getDepartmentId() != null) {
            departmentRepository.findById(req.getDepartmentId()).ifPresent(user::setDepartment);
        } else if (req.getDepartmentId() == null && req.getRole() != null) {
            user.setDepartment(null);
        }
        if (req.getMaintenanceTeamId() != null) {
            teamRepository.findById(req.getMaintenanceTeamId()).ifPresent(user::setMaintenanceTeam);
        }
        User saved = userRepository.save(user);

        // If new role is HOD and a department is set, update the department's hodUser
        if (saved.getRole() == User.Role.HOD && saved.getDepartment() != null) {
            Department dept = saved.getDepartment();
            dept.setHodUser(saved);
            departmentRepository.save(dept);
        }
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Block deletion if user still has ACTIVE (non-closed) complaints
        List<Complaint> userComplaints = complaintRepository.findBySubmitterId(id);
        long activeCount = userComplaints.stream()
            .filter(c -> c.getStatus() != Complaint.Status.CLOSED && c.getStatus() != Complaint.Status.RESOLVED)
            .count();
        if (activeCount > 0) {
            throw new RuntimeException(
                "Cannot delete user — they still have " + activeCount +
                " active complaint(s). Close or resolve all complaints first.");
        }

        // Null out submitter reference on closed/resolved complaints so FK is released
        userComplaints.forEach(c -> { c.setSubmitter(null); complaintRepository.save(c); });

        // Remove notifications for this user
        notificationRepository.deleteAll(notificationRepository.findByUserIdOrderByCreatedAtDesc(id));

        // Null out complaint log 'changedBy' references
        complaintLogRepository.findAll().stream()
            .filter(log -> user.equals(log.getChangedBy()))
            .forEach(log -> { log.setChangedBy(null); complaintLogRepository.save(log); });

        // Clear HOD reference in any department
        departmentRepository.findAll().stream()
            .filter(d -> user.equals(d.getHodUser()))
            .forEach(d -> { d.setHodUser(null); departmentRepository.save(d); });

        userRepository.deleteById(id);
    }

    public List<Department> getDepartments() { return departmentRepository.findAll(); }

    public Department createDepartment(String name) {
        Department dept = Department.builder().name(name).build();
        return departmentRepository.save(dept);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        // Unlink all users from this department so FK constraint doesn't block delete
        List<User> members = userRepository.findByDepartmentId(id);
        for (User u : members) {
            u.setDepartment(null);
            userRepository.save(u);
        }
        departmentRepository.deleteById(id);
    }

    public List<MaintenanceTeam> getTeams() { return teamRepository.findAll(); }

    public MaintenanceTeam createTeam(String name, String category) {
        MaintenanceTeam team = MaintenanceTeam.builder().name(name).category(category).build();
        return teamRepository.save(team);
    }

    @Transactional
    public void deleteTeam(Long id) {
        // Unlink complaints assigned to this team
        complaintRepository.findByAssignedTeamId(id)
            .forEach(c -> { c.setAssignedTeam(null); complaintRepository.save(c); });
        // Unlink users in this team
        userRepository.findAll().stream()
            .filter(u -> u.getMaintenanceTeam() != null && u.getMaintenanceTeam().getId().equals(id))
            .forEach(u -> { u.setMaintenanceTeam(null); userRepository.save(u); });
        teamRepository.deleteById(id);
    }
}
