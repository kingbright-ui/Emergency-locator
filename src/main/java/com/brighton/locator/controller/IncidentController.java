package com.brighton.locator.controller;

import com.brighton.locator.dto.IncidentForm;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.IncidentType;
import com.brighton.locator.model.Role;
import com.brighton.locator.service.AreaAccess;
import com.brighton.locator.service.IncidentService;
import com.brighton.locator.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService service;
    private final UserService users;

    public IncidentController(IncidentService service, UserService users) {
        this.service = service;
        this.users = users;
    }

    private void populateLists(Model model) {
        model.addAttribute("areas", service.findAreas());
        model.addAttribute("types", IncidentType.values());
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("incidentForm", new IncidentForm());
        populateLists(model);
        return "incidents/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("incidentForm") IncidentForm form, BindingResult result,
                       Model model, Principal principal, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            populateLists(model);
            return "incidents/form";
        }
        service.report(form, principal.getName());
        redirect.addFlashAttribute("success",
                "Report submitted. It will appear on the map once a volunteer or administrator verifies it.");
        return "redirect:/incidents/mine";
    }

    @GetMapping("/mine")
    public String mine(Model model, Principal principal) {
        model.addAttribute("incidents", service.mine(principal.getName()));
        return "incidents/mine";
    }

    @GetMapping("/review")
    public String review(Model model, Principal principal) {
        AppUser actor = users.getByUsername(principal.getName());
        model.addAttribute("incidents", service.pendingFor(actor));
        model.addAttribute("scopeLabel", AreaAccess.scopeLabel(actor));
        return "incidents/review";
    }

    @PostMapping("/{id}/verify")
    public String verify(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        return decide(id, true, principal, redirect);
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        return decide(id, false, principal, redirect);
    }

    private String decide(Long id, boolean approve, Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        try {
            service.review(id, approve, actor); // throws AccessDeniedException (403) for another area
            redirect.addFlashAttribute("success", approve ? "Report verified and published." : "Report rejected.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/incidents/review";
    }
}
