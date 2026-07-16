package com.srp;

import com.srp.model.*;
import com.srp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
public class ServiceRequestPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceRequestPortalApplication.class, args);
    }

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private MaintenanceTeamRepository teamRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            if (userRepository.count() > 0) return; // already seeded

            // Maintenance Teams
            MaintenanceTeam electrical = teamRepository.save(MaintenanceTeam.builder().name("Electrical Team").category("Electrical").build());
            MaintenanceTeam it         = teamRepository.save(MaintenanceTeam.builder().name("IT Support").category("IT").build());
            MaintenanceTeam plumbing   = teamRepository.save(MaintenanceTeam.builder().name("Plumbing Team").category("Plumbing").build());
            MaintenanceTeam civil      = teamRepository.save(MaintenanceTeam.builder().name("Civil Team").category("Civil").build());
            MaintenanceTeam hvac       = teamRepository.save(MaintenanceTeam.builder().name("HVAC Team").category("HVAC").build());
            MaintenanceTeam general    = teamRepository.save(MaintenanceTeam.builder().name("General Maintenance").category("General").build());

            // Admin (no department)
            User admin = userRepository.save(User.builder()
                    .name("System Admin").email("admin@portal.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN).build());

            // Departments (HOD added after user creation)
            Department deptCS   = departmentRepository.save(Department.builder().name("Computer Science").build());
            Department deptIT   = departmentRepository.save(Department.builder().name("Information Technology").build());
            Department deptEE   = departmentRepository.save(Department.builder().name("Electrical Engineering").build());
            Department deptMech = departmentRepository.save(Department.builder().name("Mechanical Engineering").build());
            Department deptECE  = departmentRepository.save(Department.builder().name("Electronics & Communication").build());
            Department deptCivil= departmentRepository.save(Department.builder().name("Civil Engineering").build());
            Department deptSci  = departmentRepository.save(Department.builder().name("Science").build());
            Department deptMgmt = departmentRepository.save(Department.builder().name("Management Studies").build());
            Department deptComm = departmentRepository.save(Department.builder().name("Commerce").build());
            Department deptArts = departmentRepository.save(Department.builder().name("Arts & Humanities").build());
            Department deptLib  = departmentRepository.save(Department.builder().name("Library").build());
            Department deptAdmin= departmentRepository.save(Department.builder().name("Administration").build());

            // HODs
            User hodCs = userRepository.save(User.builder()
                    .name("Dr. Priya Sharma").email("hod.cs@portal.com")
                    .password(passwordEncoder.encode("hod123"))
                    .role(User.Role.HOD).department(deptCS).build());
            User hodEe = userRepository.save(User.builder()
                    .name("Dr. Ramesh Kumar").email("hod.ee@portal.com")
                    .password(passwordEncoder.encode("hod123"))
                    .role(User.Role.HOD).department(deptEE).build());

            // Assign HODs to departments
            deptCS.setHodUser(hodCs); departmentRepository.save(deptCS);
            deptEE.setHodUser(hodEe); departmentRepository.save(deptEE);

            // Staff
            userRepository.save(User.builder()
                    .name("Anitha Rajan").email("staff@portal.com")
                    .password(passwordEncoder.encode("staff123"))
                    .role(User.Role.STAFF).department(deptCS).build());
            userRepository.save(User.builder()
                    .name("Vijay Patel").email("staff2@portal.com")
                    .password(passwordEncoder.encode("staff123"))
                    .role(User.Role.STAFF).department(deptEE).build());
            userRepository.save(User.builder()
                    .name("Meena Suresh").email("staff3@portal.com")
                    .password(passwordEncoder.encode("staff123"))
                    .role(User.Role.STAFF).department(deptMech).build());

            // Maintenance staff
            userRepository.save(User.builder()
                    .name("Ravi Kumar").email("maint.it@portal.com")
                    .password(passwordEncoder.encode("maint123"))
                    .role(User.Role.MAINTENANCE).maintenanceTeam(it).build());
            userRepository.save(User.builder()
                    .name("Suresh Babu").email("maint.elec@portal.com")
                    .password(passwordEncoder.encode("maint123"))
                    .role(User.Role.MAINTENANCE).maintenanceTeam(electrical).build());
            userRepository.save(User.builder()
                    .name("Arun Prakash").email("maint.general@portal.com")
                    .password(passwordEncoder.encode("maint123"))
                    .role(User.Role.MAINTENANCE).maintenanceTeam(general).build());

            System.out.println("============================================");
            System.out.println("  Service Request Portal - SEED DATA LOADED");
            System.out.println("============================================");
            System.out.println("  Admin:       admin@portal.com / admin123");
            System.out.println("  HOD (CS):    hod.cs@portal.com / hod123");
            System.out.println("  HOD (EE):    hod.ee@portal.com / hod123");
            System.out.println("  Staff:       staff@portal.com / staff123");
            System.out.println("  Maintenance: maint.it@portal.com / maint123");
            System.out.println("==> Open http://localhost:8080");
            System.out.println("============================================");
        };
    }
}
