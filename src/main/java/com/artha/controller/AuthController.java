
package com.artha.controller;

import com.artha.dto.auth.AuthResponse;
import com.artha.dto.auth.RegisterRequest;
import com.artha.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute RegisterRequest request,
            BindingResult bindingResult,
            Model model
    ) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "registrationError",
                    "Please check your details and try again."
            );
            return "auth/register";
        }

        try {
            authService.register(request);
            return "redirect:/login?registered";

        } catch (IllegalArgumentException exception) {

            model.addAttribute(
                    "registrationError",
                    exception.getMessage()
            );

            return "auth/register";
        }
    }
}
