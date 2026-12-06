package com.petshelter.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    @GetMapping("/login")
    public String login(@RequestParam(required=false) String error, @RequestParam(required=false) String logout,
                        @RequestParam(required=false) String required, Model model) {
        if (error != null) model.addAttribute("errorMessage", "Неверное имя пользователя или пароль");
        if (required != null) model.addAttribute("errorMessage", "Необходимо войти в систему");
        if (logout != null) model.addAttribute("notice", "Вы вышли из системы");
        return "login";
    }
}
