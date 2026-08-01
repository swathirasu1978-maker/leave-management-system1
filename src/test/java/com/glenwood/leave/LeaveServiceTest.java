package com.glenwood.leave;

import com.glenwood.leave.dto.LeaveRequestDTO;
import com.glenwood.leave.dto.LeaveResponseDTO;
import com.glenwood.leave.entity.LeaveStatus;
import com.glenwood.leave.entity.LeaveType;
import com.glenwood.leave.exception.InvalidLeaveRequestException;
import com.glenwood.leave.exception.OverlappingLeaveException;
import com.glenwood.leave.exception.ResourceNotFoundException;
import com.glenwood.leave.service.LeaveService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class LeaveServiceTest {

    @Autowired
    private LeaveService leaveService;

    private LeaveRequestDTO buildRequest(Long empId, String name, LocalDate start, LocalDate end) {
        LeaveRequestDTO dto = new LeaveRequestDTO();
        dto.setEmployeeId(empId);
        dto.setEmployeeName(name);
        dto.setLeaveType(LeaveType.CASUAL_LEAVE);
        dto.setStartDate(start);
        dto.setEndDate(end);
        dto.setReason("Personal work");
        return dto;
    }

    @Test
    void applyForLeave_positiveCase_createsLeaveAsPending() {
        LeaveResponseDTO response = leaveService.applyForLeave(
                buildRequest(101L, "Arun Kumar", LocalDate.now().plusDays(1), LocalDate.now().plusDays(3)));

        assertNotNull(response.getLeaveId());
        assertEquals(LeaveStatus.PENDING, response.getStatus());
    }

    @Test
    void applyForLeave_startDateAfterEndDate_throwsException() {
        assertThrows(InvalidLeaveRequestException.class, () ->
                leaveService.applyForLeave(
                        buildRequest(102L, "Priya S", LocalDate.now().plusDays(5), LocalDate.now().plusDays(2))));
    }

    @Test
    void applyForLeave_overlappingDates_throwsException() {
        leaveService.applyForLeave(
                buildRequest(103L, "Ravi", LocalDate.now().plusDays(1), LocalDate.now().plusDays(5)));

        assertThrows(OverlappingLeaveException.class, () ->
                leaveService.applyForLeave(
                        buildRequest(103L, "Ravi", LocalDate.now().plusDays(3), LocalDate.now().plusDays(6))));
    }

    @Test
    void approveLeave_pendingLeave_becomesApproved() {
        LeaveResponseDTO created = leaveService.applyForLeave(
                buildRequest(104L, "Divya", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)));

        LeaveResponseDTO approved = leaveService.approveLeave(created.getLeaveId());
        assertEquals(LeaveStatus.APPROVED, approved.getStatus());
    }

    @Test
    void approveLeave_alreadyApproved_throwsException() {
        LeaveResponseDTO created = leaveService.applyForLeave(
                buildRequest(105L, "Karan", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)));
        leaveService.approveLeave(created.getLeaveId());

        assertThrows(InvalidLeaveRequestException.class, () -> leaveService.approveLeave(created.getLeaveId()));
    }

    @Test
    void rejectLeave_alreadyRejected_throwsException() {
        LeaveResponseDTO created = leaveService.applyForLeave(
                buildRequest(106L, "Meena", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)));
        leaveService.rejectLeave(created.getLeaveId());

        assertThrows(InvalidLeaveRequestException.class, () -> leaveService.rejectLeave(created.getLeaveId()));
    }

    @Test
    void cancelLeave_pendingLeave_getsCancelled() {
        LeaveResponseDTO created = leaveService.applyForLeave(
                buildRequest(107L, "Suresh", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)));

        LeaveResponseDTO cancelled = leaveService.cancelLeave(created.getLeaveId());
        assertEquals(LeaveStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelLeave_approvedLeave_cannotBeCancelled() {
        LeaveResponseDTO created = leaveService.applyForLeave(
                buildRequest(108L, "Anjali", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2)));
        leaveService.approveLeave(created.getLeaveId());

        assertThrows(InvalidLeaveRequestException.class, () -> leaveService.cancelLeave(created.getLeaveId()));
    }

    @Test
    void getLeaveById_invalidId_throwsResourceNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> leaveService.getLeaveById(99999L));
    }

    @Test
    void getLeavesByEmployeeId_invalidEmployeeId_throwsException() {
        assertThrows(InvalidLeaveRequestException.class, () -> leaveService.getLeavesByEmployeeId(-5L));
    }

    @Test
    void getLeavesByEmployeeId_boundaryValue_zeroEmployeeId_throwsException() {
        assertThrows(InvalidLeaveRequestException.class, () -> leaveService.getLeavesByEmployeeId(0L));
    }
}
