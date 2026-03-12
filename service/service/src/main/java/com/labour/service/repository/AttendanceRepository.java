package com.labour.service.repository;

import com.labour.service.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByWorkerIdAndAttendanceDateBetween(Long workerId, LocalDate startDate, LocalDate endDate);

    List<Attendance> findByProjectIdAndAttendanceDateBetween(Long projectId, LocalDate startDate, LocalDate endDate);
    
 // ADD THIS METHOD to your existing AttendanceRepository
    @Query("SELECT a FROM Attendance a WHERE a.attendanceDate BETWEEN :start AND :end")
    List<Attendance> findByAttendanceDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

}
