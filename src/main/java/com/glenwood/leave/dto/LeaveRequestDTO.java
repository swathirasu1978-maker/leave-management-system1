package com.glenwood.leave.dto;

import com.glenwood.leave.entity.LeaveType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO used for incoming "apply for leave" requests.
 * Keeping this separate from the Entity prevents clients from
 * setting server-controlled fields such as leaveId, status, appliedOn.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequestDTO {

    @NotNull(message = "employeeId is mandatory")
    @Positive(message = "employeeId must be a positive number")
    private Long employeeId;

    @NotBlank(message = "employeeName is mandatory")
    @Size(min = 2, max = 100, message = "employeeName must be between 2 and 100 characters")
    private String employeeName;

    @NotNull(message = "leaveType is mandatory")
    private LeaveType leaveType;

    @NotNull(message = "startDate is mandatory")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @NotNull(message = "endDate is mandatory")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    @NotBlank(message = "reason is mandatory")
    @Size(min = 5, max = 500, message = "reason must be between 5 and 500 characters")
    private String reason;
}
