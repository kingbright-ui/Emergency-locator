package com.brighton.locator.controller;

import com.brighton.locator.dto.RegisterForm;
import com.brighton.locator.model.Role;
import com.brighton.locator.service.EmailService;
import com.brighton.locator.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;
    private final EmailService emailService;

    public AuthController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("areas", userService.findAreas());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult result, Model model, RedirectAttributes redirect) {
        if (form.getUsername() != null && userService.usernameTaken(form.getUsername().trim())) {
            result.rejectValue("username", "taken", "That username is already taken");
        }
        if (form.getEmail() != null && userService.emailTaken(form.getEmail().trim().toLowerCase())) {
            result.rejectValue("email", "taken", "That email is already registered");
        }
        if (form.getAccountRole() == Role.VOLUNTEER && form.getAreaId() == null) {
            result.rejectValue("areaId", "required", "Choose the area you will cover");
        }
        if (result.hasErrors()) {
            model.addAttribute("areas", userService.findAreas());
            return "register";
        }
        userService.register(form);
        redirect.addFlashAttribute("success", form.getAccountRole() == Role.VOLUNTEER
                ? "Account created. An administrator must approve it before you can log in."
                : "Account created. You can log in now.");
        return "redirect:/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email,
                                        HttpServletRequest request,
                                        RedirectAttributes redirect) {
        try {
            Optional<String> tokenOpt = userService.createPasswordResetToken(email);
            if (tokenOpt.isPresent()) {
                String forwardedProto = request.getHeader("X-Forwarded-Proto");
                String scheme = (forwardedProto != null) ? forwardedProto : request.getScheme();
                String host = request.getHeader("Host");
                String baseUrl = (host != null)
                        ? scheme + "://" + host
                        : request.getRequestURL().toString().replace(request.getRequestURI(), "");
                String resetLink = baseUrl + "/reset-password?token=" + tokenOpt.get();

                boolean sent = emailService.sendPasswordResetEmail(email.trim().toLowerCase(), resetLink);
                if (!sent) {
                    redirect.addFlashAttribute("error", "Unable to send reset email right now. Please check email server configuration.");
                    return "redirect:/forgot-password";
                }
            }
            redirect.addFlashAttribute("success",
                    "If an account exists for that email, a password reset link has been sent to your inbox (valid for 30 minutes).");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordForm(@RequestParam(value = "token", required = false) String token,
                                    Model model,
                                    RedirectAttributes redirect) {
        if (!userService.isResetTokenValid(token)) {
            redirect.addFlashAttribute("error", "This password reset link is invalid or has expired.");
            return "redirect:/forgot-password";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam("token") String token,
                                       @RequestParam("password") String password,
                                       @RequestParam("confirmPassword") String confirmPassword,
                                       RedirectAttributes redirect) {
        try {
            userService.resetPassword(token, password, confirmPassword);
            redirect.addFlashAttribute("success", "Password updated successfully. Please log in with your new password.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/reset-password?token=" + token;
        }
    }
}
