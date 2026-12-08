package com.ticketsystem.controller;

import com.ticketsystem.dto.admin.AdminStatsDto;
import com.ticketsystem.dto.admin.UserManagementDto;
import com.ticketsystem.dto.common.ApiResponse;
import com.ticketsystem.entity.Role;
import com.ticketsystem.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller handling system administration and analytics endpoints.
 * Strictly restricted to users with ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * GET /api/admin/users
     * Retrieves all registered users in the platform.
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserManagementDto>>> getAllUsers() {
        List<UserManagementDto> users = adminService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * PUT /api/admin/users/{userId}/role
     * Modifies the role assigned to a specific user.
     */
    @PutMapping("/users/{userId}/role")
    public ResponseEntity<ApiResponse<UserManagementDto>> updateUserRole(
            @PathVariable Long userId,
            @RequestBody Map<String, String> body
    ) {
        String roleStr = body.get("role");
        Role newRole = Role.valueOf(roleStr);
        UserManagementDto updated = adminService.updateUserRole(userId, newRole);
        return ResponseEntity.ok(ApiResponse.success("User role updated successfully", updated));
    }

    /**
     * GET /api/admin/statistics
     * Retrieves system-wide aggregate metrics for the admin dashboard.
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<AdminStatsDto>> getStatistics() {
        AdminStatsDto stats = adminService.getSystemStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
