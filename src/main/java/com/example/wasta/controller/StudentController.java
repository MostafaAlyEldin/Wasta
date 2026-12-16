package com.example.wasta.controller;

import com.example.wasta.model.Role;
import com.example.wasta.model.User;
import com.example.wasta.service.FavorService;
import com.example.wasta.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student")
public class StudentController {
    private final UserService userService;
    private final FavorService favorService;

    public StudentController(UserService userService, FavorService favorService) {
        this.userService = userService;
        this.favorService = favorService;
    }

    private String checkStudent(HttpSession session) {
        User loggedIn = (User) session.getAttribute("user");
        if (loggedIn == null) {
            return "redirect:/login";
        }

        // Karma and account status can change after login.
        User student = userService.findById(loggedIn.getId());
        if (student == null || !student.isActive()) {
            session.invalidate();
            return "redirect:/login";
        }
        if (student.getRole() != Role.STUDENT) {
            return "redirect:/admin";
        }

        session.setAttribute("user", student);
        return null;
    }

    @GetMapping
    public String home(HttpSession session, Model model) {
        String redirect = checkStudent(session);
        if (redirect != null) {
            return redirect;
        }

        User student = (User) session.getAttribute("user");
        model.addAttribute("student", student);
        model.addAttribute("postedCount", favorService.findPostedBy(student.getId()).size());
        model.addAttribute("helpedCount", favorService.findHelpedBy(student.getId()).size());
        return "student-home";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        String redirect = checkStudent(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("student", session.getAttribute("user"));
        return "student-profile";
    }
}
