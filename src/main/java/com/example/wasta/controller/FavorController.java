package com.example.wasta.controller;

import com.example.wasta.dto.FavorDto;
import com.example.wasta.model.User;
import com.example.wasta.service.FavorService;
import com.example.wasta.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/favors")
public class FavorController {

    private final FavorService favorService;
    private final UserService userService;

    public FavorController(FavorService favorService, UserService userService) {
        this.favorService = favorService;
        this.userService = userService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }
        User user = userService.findById(sessionUser.getId());
        model.addAttribute("currentUser", user);
        model.addAttribute("openFavors", favorService.findOpen());
        model.addAttribute("postedFavors", favorService.findPostedBy(user.getId()));
        model.addAttribute("helpingFavors", favorService.findHelpedBy(user.getId()));
        return "favor-list";
    }

    @GetMapping("/new")
    public String showForm(HttpSession session, Model model) {
        if (session.getAttribute("user") == null) {
            return "redirect:/login";
        }
        model.addAttribute("favor", new FavorDto());
        return "favor-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("favor") FavorDto dto, BindingResult result,
                         HttpSession session, Model model, RedirectAttributes redirect) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            return "favor-form";
        }
        try {
            favorService.post(dto, user.getId());
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return "favor-form";
        }
        redirect.addFlashAttribute("message", "Favor posted.");
        return "redirect:/favors";
    }

    @PostMapping("/{id}/accept")
    public String accept(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            favorService.accept(id, user.getId());
            redirect.addFlashAttribute("message", "Favor accepted. Go help!");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/favors";
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            favorService.complete(id, user.getId());
            redirect.addFlashAttribute("message", "Favor completed. Karma sent to the helper.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/favors";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        try {
            favorService.delete(id, user.getId());
            redirect.addFlashAttribute("message", "Favor deleted.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/favors";
    }
}
