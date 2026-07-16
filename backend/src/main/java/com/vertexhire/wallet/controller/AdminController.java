package com.vertexhire.wallet.controller;

import com.vertexhire.wallet.model.Dtos.AdminUserView;
import com.vertexhire.wallet.service.AdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Every endpoint here requires the ADMIN role, enforced by @PreAuthorize before the
 * method body ever runs. A valid JWT with role=USER is authenticated but still gets
 * a 403 here - that's role-based access control, distinct from plain authentication.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<AdminUserView> listUsers() {
        return adminService.listAllUsers();
    }
}
