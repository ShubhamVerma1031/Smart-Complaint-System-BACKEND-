package com.smartcomplaint.service;

import com.smartcomplaint.dto.request.ComplaintRequest;
import com.smartcomplaint.dto.responce.ComplaintResponse;
import com.smartcomplaint.entity.*;
import com.smartcomplaint.entity.enums.ComplaintStatus;
import com.smartcomplaint.exception.ResourceNotFoundException;
import com.smartcomplaint.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepo;
    private final UserRepository userRepo;
    private final DepartmentRepository departmentRepo;
    private final DepartmentService departmentService;

    /**
     * Submit a new complaint.
     * Auto-routes to the matching department if one exists with the same name as the category.
     */
    public ComplaintResponse submitComplaint(
            ComplaintRequest request,
            String email,
            String imagePath) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Auto-assign department based on category name
        Department department = null;
        if (request.getCategory() != null) {
            department = departmentService.findByName(request.getCategory()).orElse(null);
        }

        Complaint complaint = Complaint.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .location(request.getLocation())
                .status(ComplaintStatus.PENDING)
                .imageUrl(imagePath)
                .user(user)
                .department(department)
                .build();

        complaintRepo.save(complaint);
        return mapToResponse(complaint);
    }

    /** Citizen/Admin: get own complaints */
    public Page<ComplaintResponse> getComplaintsByUser(String email, int page, int size) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return complaintRepo.findByUserId(user.getId(), pageable).map(this::mapToResponse);
    }

    /**
     * Officer: get complaints for the department they are assigned to.
     * The department stores assignedOfficerId — we find it and return complaints for that dept.
     */
    public Page<ComplaintResponse> getComplaintsForOfficer(String email, int page, int size) {
        User officer = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Find the department this officer is assigned to
        Department dept = departmentRepo.findAll()
                .stream()
                .filter(d -> officer.getId().equals(d.getAssignedOfficerId()))
                .findFirst()
                .orElse(null);

        if (dept == null) {
            // Officer not yet assigned to a department — return empty page
            return Page.empty(PageRequest.of(page, size));
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return complaintRepo.findByDepartmentId(dept.getId(), pageable).map(this::mapToResponse);
    }

    /** Admin: get all complaints */
    public Page<ComplaintResponse> getAllComplaints(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return complaintRepo.findAll(pageable).map(this::mapToResponse);
    }

    /**
     * Officer/Admin: update complaint status, optionally with a work-done image.
     */
    public ComplaintResponse updateStatus(Long id, ComplaintStatus status, String workDoneImagePath) {
        Complaint complaint = complaintRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        complaint.setStatus(status);
        if (workDoneImagePath != null) {
            complaint.setWorkDoneImageUrl(workDoneImagePath);
        }
        complaintRepo.save(complaint);
        return mapToResponse(complaint);
    }

    /** Admin: assign complaint to a department manually */
    public ComplaintResponse assignDepartment(Long complaintId, Long departmentId) {
        Complaint complaint = complaintRepo.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        Department department = departmentRepo.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        complaint.setDepartment(department);
        complaintRepo.save(complaint);
        return mapToResponse(complaint);
    }

    private ComplaintResponse mapToResponse(Complaint c) {
        Department dept = c.getDepartment();
        return ComplaintResponse.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .location(c.getLocation())
                .imageUrl(c.getImageUrl())
                .workDoneImageUrl(c.getWorkDoneImageUrl())
                .status(c.getStatus().name())
                .department(dept != null ? dept.getName() : null)
                .assignedOfficerId(dept != null ? dept.getAssignedOfficerId() : null)
                .assignedOfficerName(dept != null ? dept.getAssignedOfficerName() : null)
                .userEmail(c.getUser() != null ? c.getUser().getEmail() : null)
                .createdAt(c.getCreatedAt() != null ? c.getCreatedAt().toString() : null)
                .build();
    }
}
