package com.petshelter.web.controller;

import com.petshelter.enums.AdoptionStatus;
import com.petshelter.exception.ShelterException;
import com.petshelter.model.Adoption;
import com.petshelter.model.User;
import com.petshelter.security.ShelterUserDetails;
import com.petshelter.service.AdoptionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/adoptions")
public class AdminAdoptionController {
    private final AdoptionService adoptionService;

    public AdminAdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    @GetMapping
    public String list(@RequestParam(required=false) String status, @AuthenticationPrincipal ShelterUserDetails principal,
                       Model model) throws ShelterException {
        List<Adoption> adoptions = adoptionService.getAll(principal.getUser());
        String selected = null;
        if (status != null && !status.isBlank()) {
            try {
                AdoptionStatus s = AdoptionStatus.valueOf(status);
                adoptions = adoptions.stream().filter(a -> a.getStatus() == s).collect(Collectors.toList());
                selected = s.name();
            } catch (IllegalArgumentException ignored) {
            }
        }
        model.addAttribute("adoptions", adoptions);
        model.addAttribute("selectedStatus", selected);
        model.addAttribute("statusValues", AdoptionStatus.values());
        return "admin/adoptions";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable int id, @AuthenticationPrincipal ShelterUserDetails principal,
                          RedirectAttributes redirect) {
        return transition(id, principal.getUser(), "approve", redirect);
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable int id, @AuthenticationPrincipal ShelterUserDetails principal,
                         RedirectAttributes redirect) {
        return transition(id, principal.getUser(), "reject", redirect);
    }

    @PostMapping("/{id}/complete")
    public String complete(@PathVariable int id, @AuthenticationPrincipal ShelterUserDetails principal,
                           RedirectAttributes redirect) {
        return transition(id, principal.getUser(), "complete", redirect);
    }

    private String transition(int id, User admin, String action, RedirectAttributes redirect) {
        try {
            switch (action) {
                case "approve":
                    adoptionService.approve(admin, id);
                    redirect.addFlashAttribute("notice", "Заявка одобрена");
                    break;
                case "reject":
                    adoptionService.reject(admin, id, "Отклонено администратором");
                    redirect.addFlashAttribute("notice", "Заявка отклонена");
                    break;
                default:
                    adoptionService.complete(admin, id);
                    redirect.addFlashAttribute("notice", "Заявка завершена");
            }
        } catch (ShelterException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/adoptions";
    }
}
