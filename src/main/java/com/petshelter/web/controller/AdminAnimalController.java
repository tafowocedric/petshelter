package com.petshelter.web.controller;

import com.petshelter.enums.Gender;
import com.petshelter.enums.Species;
import com.petshelter.exception.ShelterException;
import com.petshelter.model.Animal;
import com.petshelter.model.Bird;
import com.petshelter.model.Cat;
import com.petshelter.model.Dog;
import com.petshelter.security.ShelterUserDetails;
import com.petshelter.service.AnimalService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Map;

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

    @GetMapping("/new")
    public String newForm(Model model) {
        return form(model, null, null);
    }

    @PostMapping("/new")
    public String create(@RequestParam Map<String, String> params, @AuthenticationPrincipal ShelterUserDetails principal,
                         Model model, HttpServletResponse response, RedirectAttributes redirect) {
        try {
            animalService.create(principal.getUser(), buildAnimal(params));
            redirect.addFlashAttribute("notice", "Животное создано");
            return "redirect:/admin/animals";
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return form(model, null, e.getMessage());
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable int id, Model model) throws ShelterException {
        return form(model, animalService.getById(id), null);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable int id, @RequestParam Map<String, String> params,
                         @AuthenticationPrincipal ShelterUserDetails principal, Model model,
                         HttpServletResponse response, RedirectAttributes redirect) throws ShelterException {
        Animal existing = animalService.getById(id);
        try {
            Animal updated = buildAnimal(params);
            updated.setId(id);
            updated.setStatus(existing.getStatus());
            updated.setArrivalDate(existing.getArrivalDate());
            animalService.update(principal.getUser(), updated);
            redirect.addFlashAttribute("notice", "Животное обновлено");
            return "redirect:/admin/animals";
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return form(model, existing, e.getMessage());
        }
    }

    private String form(Model model, Animal animal, String error) {
        model.addAttribute("animal", animal);
        model.addAttribute("speciesValues", Species.values());
        model.addAttribute("genderValues", Gender.values());
        model.addAttribute("errorMessage", error);
        return "admin/animal-form";
    }

    private Animal buildAnimal(Map<String, String> params) {
        String name = params.get("name");
        Species species = Species.valueOf(params.get("species"));
        String breed = nullIfBlank(params.get("breed"));
        int age = Integer.parseInt(params.get("age"));
        String genderValue = params.get("gender");
        Gender gender = genderValue == null || genderValue.isEmpty() ? null : Gender.valueOf(genderValue);
        BigDecimal weight = parseWeight(params.get("weight"));
        String color = nullIfBlank(params.get("color"));
        String description = nullIfBlank(params.get("description"));
        switch (species) {
            case DOG:
                return new Dog(name, breed, age, gender, weight, color, description, isTrue(params.get("isTrained")));
            case CAT:
                return new Cat(name, breed, age, gender, weight, color, description, isTrue(params.get("isIndoor")));
            default:
                return new Bird(name, breed, age, gender, weight, color, description, isTrue(params.get("canFly")));
        }
    }

    private static String nullIfBlank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static BigDecimal parseWeight(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean isTrue(String value) {
        return value != null && value.equalsIgnoreCase("true");
    }
}
