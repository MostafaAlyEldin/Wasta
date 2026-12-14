package com.example.wasta.repository;

import com.example.wasta.model.ActivityLog;
import com.example.wasta.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    // Spring builds the query from the method name: all logs of this user, newest first
    List<ActivityLog> findByUserOrderByTimestampDesc(User user);
}
