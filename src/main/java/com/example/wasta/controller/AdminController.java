package com.example.wasta.controller;

import com.example.wasta.model.Favor;
import com.example.wasta.model.FavorStatus;
import com.example.wasta.model.Role;
import com.example.wasta.model.User;
import com.example.wasta.service.FavorService;
import com.example.wasta.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final FavorService favorService;

    public AdminController(UserService userService, FavorService favorService) {
        this.userService = userService;
        this.favorService = favorService;
    }

    private String checkAdmin(HttpSession session) {
        User loggedIn = (User) session.getAttribute("user");
        if (loggedIn == null) {
            return "redirect:/login";
        }

        User current = userService.findById(loggedIn.getId());
        if (current == null || !current.isActive()) {
            session.invalidate();
            return "redirect:/login";
        }
        if (current.getRole() != Role.ADMIN) {
            return "redirect:/student";
        }
        session.setAttribute("user", current);
        return null;
    }

    @GetMapping
    public String home(HttpSession session, Model model) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        List<Favor> favors = favorService.findAll();
        int open = 0;
        int taken = 0;
        int done = 0;
        for (Favor favor : favors) {
            if (favor.getStatus() == FavorStatus.OPEN) {
                open++;
            } else if (favor.getStatus() == FavorStatus.TAKEN) {
                taken++;
            } else if (favor.getStatus() == FavorStatus.DONE) {
                done++;
            }
        }

        model.addAttribute("studentCount", userService.findAllStudents().size());
        model.addAttribute("favorCount", favors.size());
        model.addAttribute("openCount", open);
        model.addAttribute("takenCount", taken);
        model.addAttribute("doneCount", done);
        return "admin-home";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("admin", session.getAttribute("user"));
        return "admin-profile";
    }

    @GetMapping("/users")
    public String users(HttpSession session, Model model) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("students", userService.findAllStudents());
        return "admin-users";
    }

    @PostMapping("/users/{id}/ban")
    public String toggleBan(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        // A manually entered ID must never change an admin account.
        User student = userService.findById(id);
        if (student == null || student.getRole() != Role.STUDENT) {
            flash.addFlashAttribute("error", "Student not found.");
            return "redirect:/admin/users";
        }
        student.setActive(!student.isActive());
        userService.save(student);
        flash.addFlashAttribute("message", student.getName() +
                (student.isActive() ? " can log in again." : " has been banned."));
        return "redirect:/admin/users";
    }

    @GetMapping("/favors")
    public String favors(HttpSession session, Model model) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        model.addAttribute("favors", favorService.findAll());
        return "admin-favors";
    }

    @PostMapping("/favors/{id}/delete")
    public String deleteFavor(@PathVariable Long id, HttpSession session, RedirectAttributes flash) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        try {
            favorService.adminDelete(id);
            flash.addFlashAttribute("message", "Favor deleted.");
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/favors";
    }
}
