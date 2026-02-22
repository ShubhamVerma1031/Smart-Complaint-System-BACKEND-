package com.smartcomplaint.dto.responce;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplaintResponse {

    private Long id;
    private String title;
    private String description;
    private String category;
    private String location;

    /** Complaint image uploaded by citizen */
    private String imageUrl;

    /** Work-done image uploaded by officer when updating status */
    private String workDoneImageUrl;

    private String status;
    private String department;
    private String createdAt;

    /** Email of the citizen who submitted the complaint */
    private String userEmail;

    /** Name & ID of assigned officer (from department) */
    private Long assignedOfficerId;
    private String assignedOfficerName;
}
