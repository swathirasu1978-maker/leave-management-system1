package com.glenwood.leave.repository;

import com.glenwood.leave.entity.Leave;
import com.glenwood.leave.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByEmployeeIdOrderByStartDateDesc(Long employeeId);

    /**
     * Finds leave requests for the same employee whose date range overlaps
     * the given [startDate, endDate] window, excluding requests that are
     * already REJECTED or CANCELLED (those don't block new applications).
     *
     * Overlap condition: existing.startDate <= new.endDate AND existing.endDate >= new.startDate
     */
    @Query("SELECT l FROM Leave l " +
           "WHERE l.employeeId = :employeeId " +
           "AND l.status NOT IN (com.glenwood.leave.entity.LeaveStatus.REJECTED, com.glenwood.leave.entity.LeaveStatus.CANCELLED) " +
           "AND l.startDate <= :endDate " +
           "AND l.endDate >= :startDate")
    List<Leave> findOverlappingLeaves(@Param("employeeId") Long employeeId,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    boolean existsByEmployeeId(Long employeeId);

    List<Leave> findByStatus(LeaveStatus status);
}
