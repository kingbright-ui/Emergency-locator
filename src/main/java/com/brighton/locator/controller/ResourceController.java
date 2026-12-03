package com.brighton.locator.controller;

import com.brighton.locator.dto.ResourceForm;
import com.brighton.locator.model.AppUser;
import com.brighton.locator.model.EmergencyResource;
import com.brighton.locator.model.EmergencyType;
import com.brighton.locator.model.ResourceStatus;
import com.brighton.locator.model.ResourceType;
import com.brighton.locator.model.Role;
import com.brighton.locator.service.AreaAccess;
import com.brighton.locator.service.ResourceService;
import com.brighton.locator.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService service;
    private final UserService users;

    public ResourceController(ResourceService service, UserService users) {
        this.service = service;
        this.users = users;
    }

    private void populateLists(Model model, AppUser actor) {
        model.addAttribute("areas", service.areasFor(actor));
        model.addAttribute("types", ResourceType.values());
        model.addAttribute("emergencies", EmergencyType.values());
        model.addAttribute("statuses", ResourceStatus.values());
    }

    @GetMapping
    public String list(Model model, Principal principal) {
        AppUser actor = users.getByUsername(principal.getName());
        model.addAttribute("resources", service.findAllFor(actor));
        model.addAttribute("statuses", ResourceStatus.values());
        model.addAttribute("scopeLabel", AreaAccess.scopeLabel(actor));
        if (actor.getRole() == Role.VOLUNTEER && actor.getArea() == null) {
            model.addAttribute("noArea", true);
        }
        return "resources/list";
    }

    @GetMapping("/new")
    public String createForm(Model model, Principal principal) {
        AppUser actor = users.getByUsername(principal.getName());
        ResourceForm form = new ResourceForm();
        if (actor.getRole() == Role.VOLUNTEER && actor.getArea() != null) {
            form.setAreaId(actor.getArea().getId());
        }
        model.addAttribute("resourceForm", form);
        populateLists(model, actor);
        return "resources/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        try {
            EmergencyResource r = service.getForEdit(id, actor);
            model.addAttribute("resourceForm", ResourceForm.fromEntity(r));
            populateLists(model, actor);
            return "resources/form";
        } catch (IllegalArgumentException | AccessDeniedException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/resources";
        }
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("resourceForm") ResourceForm form, BindingResult result,
                       Model model, Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        if (result.hasErrors()) {
            model.addAttribute("error", "Validation failed: Please correct the highlighted fields below.");
            populateLists(model, actor);
            return "resources/form";
        }
        boolean isNew = (form.getId() == null);
        try {
            EmergencyResource saved = service.save(form, actor);
            String action = isNew ? "created" : "updated";
            redirect.addFlashAttribute("success",
                    "Transaction valid: Facility '" + saved.getName() + "' " + action + " successfully.");
        } catch (IllegalArgumentException | AccessDeniedException e) {
            model.addAttribute("error", e.getMessage());
            populateLists(model, actor);
            return "resources/form";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "Database error: Could not save facility due to invalid or duplicate data.");
            populateLists(model, actor);
            return "resources/form";
        }
        return "redirect:/resources";
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable Long id, @RequestParam ResourceStatus status,
                         Principal principal, RedirectAttributes redirect) {
        AppUser actor = users.getByUsername(principal.getName());
        try {
            EmergencyResource updated = service.setStatus(id, status, actor);
            redirect.addFlashAttribute("success",
                    "Transaction valid: Status for '" + updated.getName() + "' updated to " + status + ".");
        } catch (IllegalArgumentException | AccessDeniedException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/resources";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String deletedName = service.delete(id);
            redirect.addFlashAttribute("success",
                    "Transaction valid: Facility '" + deletedName + "' deleted successfully.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "Cannot delete facility because it is referenced by active records.");
        }
        return "redirect:/resources";
    }
}
