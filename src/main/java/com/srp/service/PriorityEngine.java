package com.srp.service;

import com.srp.model.Complaint;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class PriorityEngine {

    private static final List<String> CRITICAL_KEYWORDS = Arrays.asList(
            "fire", "flood", "electrocution", "emergency", "explosion", "gas leak",
            "unconscious", "injury", "accident", "power outage", "server down", "critical","medical","water leakage"
    );

    private static final List<String> HIGH_KEYWORDS = Arrays.asList(
            "broken", "leaking", "failure", "failed", "dead", "unsafe",
            "no water", "no power", "no internet", "blocked", "urgent","pipe","lift"
    );

    private static final List<String> HIGH_LOCATIONS = Arrays.asList(
            "server room", "data center", "icu", "operation theatre", "main hall",
            "main gate", "reception", "generator room", "electrical room"
    );

    public Complaint.Priority calculate(String title, String description, String location) {
        String combined = (title + " " + description + " " + location).toLowerCase();
        String loc = location.toLowerCase();

        for (String kw : CRITICAL_KEYWORDS) {
            if (combined.contains(kw)) return Complaint.Priority.CRITICAL;
        }

        for (String kw : HIGH_KEYWORDS) {
            if (combined.contains(kw)) return Complaint.Priority.HIGH;
        }

        for (String loc_kw : HIGH_LOCATIONS) {
            if (loc.contains(loc_kw)) return Complaint.Priority.HIGH;
        }

        if (combined.contains("slow") || combined.contains("issue") || combined.contains("problem") || combined.contains("not working")) {
            return Complaint.Priority.MEDIUM;
        }

        return Complaint.Priority.LOW;
    }

    public LocalDateTime calculateDueAt(Complaint.Priority priority) {
        LocalDateTime now = LocalDateTime.now();
        return switch (priority) {
            case CRITICAL -> now.plusHours(4);
            case HIGH     -> now.plusHours(24);
            case MEDIUM   -> now.plusHours(72);
            case LOW      -> now.plusHours(168);
        };
    }
}
