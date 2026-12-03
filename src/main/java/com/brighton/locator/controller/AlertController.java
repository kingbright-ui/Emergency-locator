package com.brighton.locator.controller;

import com.brighton.locator.dto.AlertForm;
import com.brighton.locator.model.AlertSeverity;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.Role;
import com.brighton.locator.service.AlertService;
import com.brighton.locator.service.AreaAccess;
import com.brighton.locator.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/alerts")
public class AlertController {

    private final AlertService service;
    private final UserService users;

    public AlertController(AlertService service, UserService users) {
        this.service = service;
        this.users = users;
    }

    private void populateForm(Model model, AppUser actor) {
        model.addAttribute("areas", service.areasFor(actor));
        model.addAttribute("severities", AlertSeverity.values());
        model.addAttribute("canAllAreas", AreaAccess.isAdmin(actor));
    }

    @GetMapping
    public String list(Model model, Principal principal) {
        AppUser actor = users.getByUsername(principal.getName());
        model.addAttribute("alerts", service.findAllFor(actor));
        model.addAttribute("scopeLabel", AreaAccess.scopeLabel(actor));
        model.addAttribute("now", LocalDateTime.now());
        return "alerts/list";
    }

    @GetMapping("/new")
    public String newForm(Model model, Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        if (actor.getRole() == Role.VOLUNTEER && actor.getArea() == null) {
            redirect.addFlashAttribute("error", "No area is assigned to your account yet. Ask an administrator.");
            return "redirect:/alerts";
        }
        AlertForm form = new AlertForm();
        if (actor.getRole() == Role.VOLUNTEER) {
            form.setAreaId(actor.getArea().getId());
        }
        model.addAttribute("alertForm", form);
        populateForm(model, actor);
        return "alerts/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("alertForm") AlertForm form, BindingResult result,
                       Model model, Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        if (result.hasErrors()) {
            populateForm(model, actor);
            return "alerts/form";
        }
        try {
            service.publish(form, actor); // AccessDeniedException (403) if outside the actor's area
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/alerts";
        }
        redirect.addFlashAttribute("success", "Alert published. It is now visible on the public map page.");
        return "redirect:/alerts";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        try {
            service.deactivate(id, actor);
            redirect.addFlashAttribute("success", "Alert deactivated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/alerts";
    }
}
