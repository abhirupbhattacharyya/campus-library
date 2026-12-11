package com.example.campuslibrary;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerStudent(@RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        String cleanEmail = email.trim().toLowerCase();

        if (name.isBlank() || cleanEmail.isBlank()) {
            model.addAttribute("error", "Name and email are required.");
            return "register";
        }
        if (password.length() < 6) {
            model.addAttribute("error", "Password must be at least 6 characters.");
            return "register";
        }
        if (userRepository.existsByEmail(cleanEmail)) {
            model.addAttribute("error", "An account with this email already exists.");
            return "register";
        }

        AppUser student = new AppUser();
        student.setName(name.trim());
        student.setEmail(cleanEmail);
        student.setPassword(passwordEncoder.encode(password));
        student.setRole(Role.STUDENT);
        userRepository.save(student);

        return "redirect:/login?registered";
    }
}