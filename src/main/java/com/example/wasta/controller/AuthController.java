package com.example.wasta.controller;

import com.example.wasta.dto.LoginDto;
import com.example.wasta.dto.RegisterDto;
import com.example.wasta.model.Role;
import com.example.wasta.model.User;
import com.example.wasta.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.CookieValue;
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (user.getRole() == Role.ADMIN) {
            return "redirect:/admin";
        }
        return "redirect:/student";
    }

    @GetMapping("/login")
    public String showLogin(@CookieValue(value = "rememberedEmail", required = false) String rememberedEmail,
                            Model model) {
        LoginDto dto = new LoginDto();
        if (rememberedEmail != null) {
            dto.setEmail(rememberedEmail);
            dto.setRememberMe(true);
        }
        model.addAttribute("login", dto);
        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("login") LoginDto dto, BindingResult result,
                        HttpSession session, HttpServletResponse response, Model model) {
        if (result.hasErrors()) {
            return "login";
        }
        User user = userService.login(dto);
        if (user == null) {
            model.addAttribute("error", "Wrong email or password.");
            return "login";
        }
        session.setAttribute("user", user);

        Cookie cookie = new Cookie("rememberedEmail", dto.getEmail());
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        if (dto.isRememberMe()) {
            cookie.setMaxAge(7 * 24 * 60 * 60);
        } else {
            cookie.setMaxAge(0);
        }
        response.addCookie(cookie);

        return "redirect:/";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("register", new RegisterDto());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("register") RegisterDto dto, BindingResult result,
                           Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        String error = userService.register(dto);
        if (error != null) {
            model.addAttribute("error", error);
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}
