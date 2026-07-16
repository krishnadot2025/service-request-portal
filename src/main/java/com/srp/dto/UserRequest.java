package com.srp.dto;

import lombok.Data;

@Data
public class UserRequest {
    private String name;
    private String email;
    private String password;
    private String role; // STAFF, HOD, MAINTENANCE, ADMIN
    private Long departmentId;
    private Long maintenanceTeamId;
}
