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

    public void log(User user, String action, int points) {
        ActivityLog entry = new ActivityLog(user, action, points);
        activityLogRepository.save(entry);
    }

    public List<ActivityLog> getHistory(User user) {
        return activityLogRepository.findByUserOrderByTimestampDesc(user);
    }
}
