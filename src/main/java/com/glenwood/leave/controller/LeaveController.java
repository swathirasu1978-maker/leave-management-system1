package com.glenwood.leave.controller;

import com.glenwood.leave.dto.ApiResponse;
import com.glenwood.leave.dto.LeaveRequestDTO;
import com.glenwood.leave.dto.LeaveResponseDTO;
import com.glenwood.leave.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@Tag(name = "Leave Management", description = "APIs for applying, viewing and managing employee leave requests")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // ---------------------------------------------------------------
    // POST /api/leaves  -> Apply for leave
    // ---------------------------------------------------------------
    @PostMapping
    @Operation(summary = "Apply for a new leave request")
    public ResponseEntity<ApiResponse<LeaveResponseDTO>> applyForLeave(
            @Valid @RequestBody LeaveRequestDTO requestDTO) {
        LeaveResponseDTO created = leaveService.applyForLeave(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Leave request submitted successfully.", created));
    }

    // ---------------------------------------------------------------
    // GET /api/leaves  -> View all leave requests
    // ---------------------------------------------------------------
    @GetMapping
    @Operation(summary = "View all leave requests")
    public ResponseEntity<ApiResponse<List<LeaveResponseDTO>>> getAllLeaves() {
        List<LeaveResponseDTO> leaves = leaveService.getAllLeaves();
        return ResponseEntity.ok(ApiResponse.success("Leave requests fetched successfully.", leaves));
    }

    // ---------------------------------------------------------------
    // GET /api/leaves/{leaveId}  -> View a single leave request
    // ---------------------------------------------------------------
    @GetMapping("/{leaveId}")
    @Operation(summary = "View a single leave request by its ID")
    public ResponseEntity<ApiResponse<LeaveResponseDTO>> getLeaveById(@PathVariable Long leaveId) {
        LeaveResponseDTO leave = leaveService.getLeaveById(leaveId);
        return ResponseEntity.ok(ApiResponse.success("Leave request fetched successfully.", leave));
    }

    // ---------------------------------------------------------------
    // GET /api/leaves/employee/{employeeId}  -> View leaves for an employee
    // ---------------------------------------------------------------
    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "View all leave requests raised by a particular employee")
    public ResponseEntity<ApiResponse<List<LeaveResponseDTO>>> getLeavesByEmployeeId(
            @PathVariable Long employeeId) {
        List<LeaveResponseDTO> leaves = leaveService.getLeavesByEmployeeId(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Leave requests for employee " + employeeId + " fetched successfully.", leaves));
    }

    // ---------------------------------------------------------------
    // PUT /api/leaves/{leaveId}/approve  -> Approve a leave request
    // ---------------------------------------------------------------
    @PutMapping("/{leaveId}/approve")
    @Operation(summary = "Approve a pending leave request")
    public ResponseEntity<ApiResponse<LeaveResponseDTO>> approveLeave(@PathVariable Long leaveId) {
        LeaveResponseDTO updated = leaveService.approveLeave(leaveId);
        return ResponseEntity.ok(ApiResponse.success("Leave request approved successfully.", updated));
    }

    // ---------------------------------------------------------------
    // PUT /api/leaves/{leaveId}/reject  -> Reject a leave request
    // ---------------------------------------------------------------
    @PutMapping("/{leaveId}/reject")
    @Operation(summary = "Reject a pending leave request")
    public ResponseEntity<ApiResponse<LeaveResponseDTO>> rejectLeave(@PathVariable Long leaveId) {
        LeaveResponseDTO updated = leaveService.rejectLeave(leaveId);
        return ResponseEntity.ok(ApiResponse.success("Leave request rejected successfully.", updated));
    }

    // ---------------------------------------------------------------
    // PUT /api/leaves/{leaveId}/cancel  -> Cancel a pending leave request
    // ---------------------------------------------------------------
    @PutMapping("/{leaveId}/cancel")
    @Operation(summary = "Cancel a pending leave request")
    public ResponseEntity<ApiResponse<LeaveResponseDTO>> cancelLeave(@PathVariable Long leaveId) {
        LeaveResponseDTO updated = leaveService.cancelLeave(leaveId);
        return ResponseEntity.ok(ApiResponse.success("Leave request cancelled successfully.", updated));
    }
}
