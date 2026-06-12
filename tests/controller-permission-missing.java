package com.example.test;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.annotation.Secured;
import javax.annotation.security.RolesAllowed;

// ruleid: controller-permission-missing
@RestController
@RequestMapping("/api/admin/users")
class BadAdminController {

    // ruleid: controller-permission-missing
    @PostMapping("/create")
    public String createUser() {
        return "created";
    }

    // ruleid: controller-permission-missing
    @PutMapping("/{id}")
    public String updateUser(@PathVariable Long id) {
        return "updated";
    }

    // ruleid: controller-permission-missing
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        return "deleted";
    }

    // ok: controller-permission-missing
    @GetMapping("/list")
    public String listUsers() {
        return "list";
    }
}

// ok: controller-permission-missing
@RestController
@RequestMapping("/api/admin/settings")
class GoodAdminController {

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/update")
    public String updateSettings() {
        return "updated";
    }

    @Secured("ROLE_ADMIN")
    @PutMapping("/{id}")
    public String modifySetting(@PathVariable Long id) {
        return "modified";
    }

    @RolesAllowed("ADMIN")
    @DeleteMapping("/{id}")
    public String deleteSetting(@PathVariable Long id) {
        return "deleted";
    }
}
