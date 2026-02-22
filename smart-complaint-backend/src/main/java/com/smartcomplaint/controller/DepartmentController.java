package com.smartcomplaint.controller;

import com.smartcomplaint.entity.Department;
import com.smartcomplaint.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@CrossOrigin(value = "*")
public class DepartmentController {

    private final DepartmentService departmentService;

    /** Admin: create a department */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Department> create(@RequestBody Department department) {
        return ResponseEntity.ok(departmentService.createDepartment(department));
    }

    /**
     * Get all departments — accessible by all authenticated users.
     * Citizens need this list to show department names on the submit form.
     * Officers need it to know which department they belong to.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER', 'CITIZEN')")
    public ResponseEntity<List<Department>> getAll() {
        return ResponseEntity.ok(departmentService.getAllDepartments());
    }

    /**
     * Admin: assign an Officer to a Department.
     * PUT /api/departments/{id}/assign-officer?officerId=5
     */
    @PutMapping("/{id}/assign-officer")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Department> assignOfficer(
            @PathVariable Long id,
            @RequestParam Long officerId) {
        return ResponseEntity.ok(departmentService.assignOfficer(id, officerId));
    }
}
