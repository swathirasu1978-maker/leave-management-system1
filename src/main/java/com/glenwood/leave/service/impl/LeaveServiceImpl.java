package com.glenwood.leave.service.impl;

import com.glenwood.leave.dto.LeaveRequestDTO;
import com.glenwood.leave.dto.LeaveResponseDTO;
import com.glenwood.leave.entity.Leave;
import com.glenwood.leave.entity.LeaveStatus;
import com.glenwood.leave.exception.InvalidLeaveRequestException;
import com.glenwood.leave.exception.OverlappingLeaveException;
import com.glenwood.leave.exception.ResourceNotFoundException;
import com.glenwood.leave.repository.LeaveRepository;
import com.glenwood.leave.service.LeaveService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;

    public LeaveServiceImpl(LeaveRepository leaveRepository) {
        this.leaveRepository = leaveRepository;
    }

    // ----------------------------------------------------------------
    // Apply for leave
    // ----------------------------------------------------------------
    @Override
    public LeaveResponseDTO applyForLeave(LeaveRequestDTO dto) {

        // Rule: start date cannot be after end date
        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new InvalidLeaveRequestException(
                    "Leave start date (" + dto.getStartDate() + ") cannot be after end date (" + dto.getEndDate() + ").");
        }

        // Rule: employee cannot apply for overlapping leave
        List<Leave> overlaps = leaveRepository.findOverlappingLeaves(
                dto.getEmployeeId(), dto.getStartDate(), dto.getEndDate());
        if (!overlaps.isEmpty()) {
            throw new OverlappingLeaveException(
                    "Employee " + dto.getEmployeeId() + " already has a leave request (ID: " +
                            overlaps.get(0).getLeaveId() + ") overlapping the requested dates.");
        }

        Leave leave = Leave.builder()
                .employeeId(dto.getEmployeeId())
                .employeeName(dto.getEmployeeName())
                .leaveType(dto.getLeaveType())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .reason(dto.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        Leave saved = leaveRepository.save(leave);
        return toResponseDTO(saved);
    }

    // ----------------------------------------------------------------
    // View all
    // ----------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponseDTO> getAllLeaves() {
        return leaveRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // View by id
    // ----------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public LeaveResponseDTO getLeaveById(Long leaveId) {
        Leave leave = findLeaveOrThrow(leaveId);
        return toResponseDTO(leave);
    }

    // ----------------------------------------------------------------
    // View by employee
    // ----------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponseDTO> getLeavesByEmployeeId(Long employeeId) {
        // Rule: invalid employee IDs should be handled
        if (employeeId == null || employeeId <= 0) {
            throw new InvalidLeaveRequestException("employeeId must be a positive number.");
        }

        List<Leave> leaves = leaveRepository.findByEmployeeIdOrderByStartDateDesc(employeeId);
        // Returning an empty list (200 OK) rather than 404 -- "no leave history yet"
        // is a valid state for an existing employee, not an error condition.
        return leaves.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------
    // Approve
    // ----------------------------------------------------------------
    @Override
    public LeaveResponseDTO approveLeave(Long leaveId) {
        Leave leave = findLeaveOrThrow(leaveId);

        if (leave.getStatus() == LeaveStatus.APPROVED) {
            throw new InvalidLeaveRequestException("Leave request " + leaveId + " is already APPROVED.");
        }
        if (leave.getStatus() == LeaveStatus.REJECTED) {
            throw new InvalidLeaveRequestException("Leave request " + leaveId + " was REJECTED and cannot be approved.");
        }
        if (leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new InvalidLeaveRequestException("Leave request " + leaveId + " was CANCELLED and cannot be approved.");
        }

        leave.setStatus(LeaveStatus.APPROVED);
        return toResponseDTO(leaveRepository.save(leave));
    }

    // ----------------------------------------------------------------
    // Reject
    // ----------------------------------------------------------------
    @Override
    public LeaveResponseDTO rejectLeave(Long leaveId) {
        Leave leave = findLeaveOrThrow(leaveId);

        if (leave.getStatus() == LeaveStatus.REJECTED) {
            throw new InvalidLeaveRequestException("Leave request " + leaveId + " is already REJECTED.");
        }
        if (leave.getStatus() == LeaveStatus.APPROVED) {
            throw new InvalidLeaveRequestException("Leave request " + leaveId + " is already APPROVED and cannot be rejected.");
        }
        if (leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new InvalidLeaveRequestException("Leave request " + leaveId + " was CANCELLED and cannot be rejected.");
        }

        leave.setStatus(LeaveStatus.REJECTED);
        return toResponseDTO(leaveRepository.save(leave));
    }

    // ----------------------------------------------------------------
    // Cancel (only a PENDING leave can be cancelled)
    // ----------------------------------------------------------------
    @Override
    public LeaveResponseDTO cancelLeave(Long leaveId) {
        Leave leave = findLeaveOrThrow(leaveId);

        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new InvalidLeaveRequestException(
                    "Only a PENDING leave request can be cancelled. Current status: " + leave.getStatus());
        }

        leave.setStatus(LeaveStatus.CANCELLED);
        return toResponseDTO(leaveRepository.save(leave));
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    private Leave findLeaveOrThrow(Long leaveId) {
        if (leaveId == null || leaveId <= 0) {
            throw new InvalidLeaveRequestException("leaveId must be a positive number.");
        }
        return leaveRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found with ID: " + leaveId));
    }

    private LeaveResponseDTO toResponseDTO(Leave leave) {
        return LeaveResponseDTO.builder()
                .leaveId(leave.getLeaveId())
                .employeeId(leave.getEmployeeId())
                .employeeName(leave.getEmployeeName())
                .leaveType(leave.getLeaveType())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .reason(leave.getReason())
                .status(leave.getStatus())
                .appliedOn(leave.getAppliedOn())
                .lastUpdatedOn(leave.getLastUpdatedOn())
                .build();
    }
}
