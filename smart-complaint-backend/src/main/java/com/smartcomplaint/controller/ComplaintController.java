package com.smartcomplaint.controller;

import com.smartcomplaint.dto.request.ComplaintRequest;
import com.smartcomplaint.dto.responce.ComplaintResponse;
import com.smartcomplaint.entity.enums.ComplaintStatus;
import com.smartcomplaint.service.ComplaintService;
import com.smartcomplaint.util.FileUploadUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.io.IOException;
import java.security.Principal;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final FileUploadUtil fileUploadUtil;

    /** CITIZEN/ADMIN: Submit complaint as JSON (no image) */
    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('CITIZEN', 'ADMIN')")
    public ResponseEntity<ComplaintResponse> submitComplaint(
            @RequestBody @Valid ComplaintRequest request,
            Principal principal) {

        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(complaintService.submitComplaint(request, principal.getName(), null));
    }

    /** CITIZEN/ADMIN: Submit complaint WITH optional image */
    @PostMapping(value = "/submit-with-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('CITIZEN', 'ADMIN')")
    public ResponseEntity<ComplaintResponse> submitComplaintWithFile(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "location", required = false) String location,
            @RequestPart(value = "file", required = false) MultipartFile file,
            Principal principal) throws IOException {

        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        ComplaintRequest request = new ComplaintRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setCategory(category);
        request.setLocation(location);

        String filePath = fileUploadUtil.saveFile(file);
        return ResponseEntity.ok(complaintService.submitComplaint(request, principal.getName(), filePath));
    }

    /**
     * CITIZEN: view their own submitted complaints.
     * OFFICER: view complaints assigned to their department.
     */
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('CITIZEN', 'ADMIN', 'OFFICER')")
    public ResponseEntity<Page<ComplaintResponse>> myComplaints(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {

        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String role = ((org.springframework.security.core.userdetails.UserDetails)
                ((org.springframework.security.authentication.UsernamePasswordAuthenticationToken)
                        principal).getPrincipal()).getAuthorities()
                .stream().findFirst().map(Object::toString).orElse("");

        Page<ComplaintResponse> result;
        if (role.equals("ROLE_OFFICER")) {
            result = complaintService.getComplaintsForOfficer(principal.getName(), page, size);
        } else {
            result = complaintService.getComplaintsByUser(principal.getName(), page, size);
        }
        return ResponseEntity.ok(result);
    }

    /** ADMIN: view ALL complaints */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ComplaintResponse>> getAllComplaints(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(complaintService.getAllComplaints(page, size));
    }

    /** ADMIN: view complaints of a specific user by email */
    @GetMapping("/by-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<ComplaintResponse>> getComplaintsByUser(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(complaintService.getComplaintsByUser(email, page, size));
    }

    /**
     * OFFICER/ADMIN: Update complaint status (JSON, no image).
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ComplaintResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status) {
        return ResponseEntity.ok(complaintService.updateStatus(id, status, null));
    }

    /**
     * OFFICER/ADMIN: Update complaint status WITH optional work-done image.
     */
    @PostMapping(value = "/{id}/update-status", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER')")
    public ResponseEntity<ComplaintResponse> updateStatusWithImage(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status,
            @RequestPart(value = "workDoneImage", required = false) MultipartFile workDoneImage)
            throws IOException {

        String imagePath = fileUploadUtil.saveFile(workDoneImage);
        return ResponseEntity.ok(complaintService.updateStatus(id, status, imagePath));
    }

    /** ADMIN: assign complaint to a department */
    @PutMapping("/{id}/assign-department")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ComplaintResponse> assignDepartment(
            @PathVariable Long id,
            @RequestParam Long departmentId) {
        return ResponseEntity.ok(complaintService.assignDepartment(id, departmentId));
    }
}
