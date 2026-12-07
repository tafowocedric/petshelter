package com.petshelter.web.controller;

import com.petshelter.exception.ShelterException;
import com.petshelter.security.ShelterUserDetails;
import com.petshelter.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal ShelterUserDetails principal, Model model) throws ShelterException {
        model.addAttribute("users", userService.getAll(principal.getUser()));
        model.addAttribute("currentUserId", principal.getUser().getId());
        return "admin/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable int id, @AuthenticationPrincipal ShelterUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            userService.delete(principal.getUser(), id);
            redirect.addFlashAttribute("notice", "Пользователь удалён");
        } catch (ShelterException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
