package com.brighton.locator.controller;

import com.brighton.locator.model.EmergencyType;
import com.brighton.locator.model.ResourceType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("types", ResourceType.values());
        model.addAttribute("emergencies", EmergencyType.values());
        return "index";
    }
}
