package com.example.wasta.controller;

import com.example.wasta.model.User;
import com.example.wasta.service.ActivityLogService;
import com.example.wasta.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HistoryController {

    private final ActivityLogService activityLogService;
    private final UserService userService;

    public HistoryController(ActivityLogService activityLogService, UserService userService) {
        this.activityLogService = activityLogService;
        this.userService = userService;
    }

    @GetMapping("/history")
    public String showHistory(HttpSession session, Model model) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        // the user in the session is a copy from login time, so read it again
        // from the database to show the current karma
        User user = userService.findById(sessionUser.getId());
        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("logs", activityLogService.getHistory(user));
        return "history";
    }
}
