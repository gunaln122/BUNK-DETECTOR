package com.example.second_app.repository;

import com.example.second_app.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByStatusOrderByDateAsc(String status);
}
