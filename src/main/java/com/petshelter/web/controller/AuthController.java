package com.petshelter.web.controller;

import com.petshelter.exception.ShelterException;
import com.petshelter.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(required=false) String error, @RequestParam(required=false) String logout,
                        @RequestParam(required=false) String required, Model model) {
        if (error != null) model.addAttribute("errorMessage", "Неверное имя пользователя или пароль");
        if (required != null) model.addAttribute("errorMessage", "Необходимо войти в систему");
        if (logout != null) model.addAttribute("notice", "Вы вышли из системы");
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password,
                           @RequestParam String fullName, @RequestParam String email,
                           @RequestParam(required=false) String phone, HttpServletRequest request,
                           Model model) throws ServletException {
        try {
            authService.register(username, password, fullName, email, phone);
        } catch (ShelterException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("fullName", fullName);
            model.addAttribute("email", email);
            model.addAttribute("phone", phone);
            return "register";
        }
        request.login(username.trim(), password);
        return "redirect:/browse";
    }
}
