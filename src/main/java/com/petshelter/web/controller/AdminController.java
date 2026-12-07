package com.petshelter.web.controller;

import com.petshelter.enums.AdoptionStatus;
import com.petshelter.enums.AnimalStatus;
import com.petshelter.exception.ShelterException;
import com.petshelter.service.AdoptionService;
import com.petshelter.service.AnimalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AnimalService animalService;
    private final AdoptionService adoptionService;

    public AdminController(AnimalService animalService, AdoptionService adoptionService) {
        this.animalService = animalService;
        this.adoptionService = adoptionService;
    }

    @GetMapping
    public String dashboard(Model model) throws ShelterException {
        model.addAttribute("totalAnimals", animalService.countAll());
        model.addAttribute("available", animalService.countByStatus(AnimalStatus.AVAILABLE));
        model.addAttribute("adopted", animalService.countByStatus(AnimalStatus.ADOPTED));
        model.addAttribute("pendingAdoptions", adoptionService.countByStatus(AdoptionStatus.PENDING));
        return "admin/dashboard";
    }
}
