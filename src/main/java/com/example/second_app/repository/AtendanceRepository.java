package com.example.second_app.repository;
import com.example.second_app.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.*;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByNameIgnoreCaseAndDate(String name, LocalDate date);
    List<Attendance> findByNameIgnoreCaseOrderByDateDesc(String name);
}
