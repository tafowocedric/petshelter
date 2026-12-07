package com.petshelter.web.controller;

import com.petshelter.exception.ShelterException;
import com.petshelter.security.ShelterUserDetails;
import com.petshelter.service.AnimalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/animals")
public class AdminAnimalController {
    private final AnimalService animalService;

    public AdminAnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping
    public String list(Model model) throws ShelterException {
        model.addAttribute("animals", animalService.getAll());
        return "admin/animals";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable int id, @AuthenticationPrincipal ShelterUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            animalService.delete(principal.getUser(), id);
            redirect.addFlashAttribute("notice", "Животное удалено");
        } catch (ShelterException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/animals";
    }
}
