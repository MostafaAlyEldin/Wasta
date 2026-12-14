package com.example.wasta.service;

import com.example.wasta.model.ActivityLog;
import com.example.wasta.model.User;
import com.example.wasta.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    // Save one row in the user's history, e.g. log(user, "Completed favor: Buy coffee", -5)
    public void log(User user, String action, int points) {
        ActivityLog entry = new ActivityLog(user, action, points);
        activityLogRepository.save(entry);
    }

    // All of the user's history, newest first (used by history.html)
    public List<ActivityLog> getHistory(User user) {
        return activityLogRepository.findByUserOrderByTimestampDesc(user);
    }
}
