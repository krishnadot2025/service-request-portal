package com.srp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private Long userId;
    private String name;
    private String email;
    private String role;
    private Long departmentId;
    private String departmentName;
    private Long maintenanceTeamId;
}
