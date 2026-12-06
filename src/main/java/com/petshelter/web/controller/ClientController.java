package com.petshelter.web.controller;

import com.petshelter.enums.AnimalStatus;
import com.petshelter.enums.Species;
import com.petshelter.exception.ShelterException;
import com.petshelter.model.Animal;
import com.petshelter.security.ShelterUserDetails;
import com.petshelter.service.AdoptionService;
import com.petshelter.service.AnimalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ClientController {
    private final AnimalService animalService;
    private final AdoptionService adoptionService;

    public ClientController(AnimalService animalService, AdoptionService adoptionService) {
        this.animalService = animalService;
        this.adoptionService = adoptionService;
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

    @GetMapping("/animals/{id}")
    public String detail(@PathVariable int id, Model model) throws ShelterException {
        model.addAttribute("animal", animalService.getById(id));
        return "animal-detail";
    }

    @PostMapping("/animals/{id}/adopt")
    public String adopt(@PathVariable int id, @RequestParam(required=false) String notes,
                        @AuthenticationPrincipal ShelterUserDetails principal, RedirectAttributes redirect) {
        try {
            adoptionService.request(principal.getUser(), id, notes);
            redirect.addFlashAttribute("notice", "Заявка подана");
            return "redirect:/my-adoptions";
        } catch (ShelterException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/animals/" + id;
        }
    }

    @GetMapping("/my-adoptions")
    public String myAdoptions(@AuthenticationPrincipal ShelterUserDetails principal, Model model) throws ShelterException {
        model.addAttribute("adoptions", adoptionService.getMyAdoptions(principal.getUser()));
        return "my-adoptions";
    }

    @PostMapping("/my-adoptions/{id}/cancel")
    public String cancel(@PathVariable int id, @AuthenticationPrincipal ShelterUserDetails principal,
                         RedirectAttributes redirect) {
        try {
            adoptionService.cancel(principal.getUser(), id);
            redirect.addFlashAttribute("notice", "Заявка отменена");
        } catch (ShelterException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/my-adoptions";
    }
}
