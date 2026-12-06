package com.petshelter.web.controller;

import com.petshelter.enums.AnimalStatus;
import com.petshelter.enums.Species;
import com.petshelter.exception.ShelterException;
import com.petshelter.model.Animal;
import com.petshelter.service.AnimalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ClientController {
    private final AnimalService animalService;

    public ClientController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping("/browse")
    public String browse(@RequestParam(required=false) String species, Model model) throws ShelterException {
        List<Animal> animals = animalService.getAvailable();
        String selected = null;
        if (species != null && !species.isBlank()) {
            try {
                Species s = Species.valueOf(species);
                animals = animalService.search(s).stream()
                        .filter(a -> a.getStatus() == AnimalStatus.AVAILABLE)
                        .collect(Collectors.toList());
                selected = s.name();
            } catch (IllegalArgumentException ignored) {
            }
        }
        model.addAttribute("animals", animals);
        model.addAttribute("selectedSpecies", selected);
        model.addAttribute("speciesValues", Species.values());
        return "browse";
    }
}
