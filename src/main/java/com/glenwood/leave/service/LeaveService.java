package com.glenwood.leave.service;

import com.glenwood.leave.dto.LeaveRequestDTO;
import com.glenwood.leave.dto.LeaveResponseDTO;

import java.util.List;

public interface LeaveService {

    LeaveResponseDTO applyForLeave(LeaveRequestDTO requestDTO);

    List<LeaveResponseDTO> getAllLeaves();

    LeaveResponseDTO getLeaveById(Long leaveId);

    List<LeaveResponseDTO> getLeavesByEmployeeId(Long employeeId);

    LeaveResponseDTO approveLeave(Long leaveId);

    LeaveResponseDTO rejectLeave(Long leaveId);

    LeaveResponseDTO cancelLeave(Long leaveId);
}
