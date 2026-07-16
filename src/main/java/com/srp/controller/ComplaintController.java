package com.srp.controller;

import com.srp.dto.ComplaintRequest;
import com.srp.model.*;
import com.srp.service.ComplaintService;
import com.srp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired private ComplaintService complaintService;
    @Autowired private UserService userService;

    private Long currentUserId(UserDetails ud) {
        return userService.getByEmail(ud.getUsername()).map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping
    public List<Complaint> getAll(@AuthenticationPrincipal UserDetails ud) {
        User user = userService.getByEmail(ud.getUsername()).orElseThrow();
        return switch (user.getRole()) {
            case ADMIN -> complaintService.getAll();
            case HOD   -> complaintService.getByDepartment(user.getDepartment().getId());
            case MAINTENANCE -> complaintService.getByTeam(user.getMaintenanceTeam() != null
                    ? user.getMaintenanceTeam().getId() : -1L);
            case STAFF -> complaintService.getBySubmitter(user.getId());
        };
    }

    @GetMapping("/my")
    public List<Complaint> getMyComplaints(@AuthenticationPrincipal UserDetails ud) {
        return complaintService.getBySubmitter(currentUserId(ud));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return complaintService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/logs")
    public List<ComplaintLog> getLogs(@PathVariable Long id) {
        return complaintService.getLogs(id);
    }

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> submit(
            @RequestPart("title") String title,
            @RequestPart("description") String description,
            @RequestPart("category") String category,
            @RequestPart("location") String location,
            @RequestPart(value = "evidence", required = false) MultipartFile evidence,
            @AuthenticationPrincipal UserDetails ud) {
        try {
            ComplaintRequest req = new ComplaintRequest();
            req.setTitle(title);
            req.setDescription(description);
            req.setCategory(category);
            req.setLocation(location);
            Complaint complaint = complaintService.submit(req, currentUserId(ud), evidence);
            return ResponseEntity.ok(complaint);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserDetails ud) {
        try {
            Complaint c = complaintService.updateStatus(id, body.get("status"),
                    body.getOrDefault("note", ""), currentUserId(ud));
            return ResponseEntity.ok(c);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<?> assign(
            @PathVariable Long id,
            @RequestBody Map<String, Long> body,
            @AuthenticationPrincipal UserDetails ud) {
        try {
            Complaint c = complaintService.assignTeam(id, body.get("teamId"), currentUserId(ud));
            return ResponseEntity.ok(c);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
