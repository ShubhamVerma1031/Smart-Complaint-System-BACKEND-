package com.smartcomplaint.service;

import com.smartcomplaint.entity.Department;
import com.smartcomplaint.entity.User;
import com.smartcomplaint.entity.enums.Role;
import com.smartcomplaint.exception.ResourceNotFoundException;
import com.smartcomplaint.repository.DepartmentRepository;
import com.smartcomplaint.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepo;
    private final UserRepository userRepo;

    public Department createDepartment(Department department) {
        return departmentRepo.save(department);
    }

    public List<Department> getAllDepartments() {
        return departmentRepo.findAll();
    }

    /**
     * Admin assigns an Officer to a Department.
     * The officer will see complaints routed to this department.
     */
    public Department assignOfficer(Long departmentId, Long officerId) {
        Department department = departmentRepo.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        User officer = userRepo.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (officer.getRole() != Role.OFFICER) {
            throw new IllegalArgumentException("User is not an OFFICER: " + officer.getEmail());
        }

        department.setAssignedOfficerId(officerId);
        department.setAssignedOfficerName(officer.getName());
        return departmentRepo.save(department);
    }

    /** Find department by name (case-insensitive) — used for auto-routing by category */
    public Optional<Department> findByName(String name) {
        return departmentRepo.findAll()
                .stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst();
    }
}
