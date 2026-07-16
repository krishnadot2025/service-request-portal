package com.srp.service;

import com.srp.model.MaintenanceTeam;
import com.srp.repository.MaintenanceTeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AutoAssignService {

    @Autowired
    private MaintenanceTeamRepository teamRepository;

    private static final java.util.Map<String, String> CATEGORY_TO_TEAM = new java.util.HashMap<>();

    static {
        CATEGORY_TO_TEAM.put("Electrical",  "Electrical");
        CATEGORY_TO_TEAM.put("IT",          "IT");
        CATEGORY_TO_TEAM.put("Plumbing",    "Plumbing");
        CATEGORY_TO_TEAM.put("Civil",       "Civil");
        CATEGORY_TO_TEAM.put("HVAC",        "HVAC");
        CATEGORY_TO_TEAM.put("General",     "General");
    }

    public Optional<MaintenanceTeam> assignTeam(String category) {
        String teamCategory = CATEGORY_TO_TEAM.getOrDefault(category, "General");
        return teamRepository.findByCategory(teamCategory)
                .or(() -> teamRepository.findByCategory("General"));
    }
}
