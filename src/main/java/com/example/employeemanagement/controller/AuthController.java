package com.example.employeemanagement.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.employeemanagement.repository.UserRepository;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // @GetMapping("/register")
    // public String showRegisterForm(Model model) {
    //     model.addAttribute("user", new User());
    //     return "register";
    // }

    // @PostMapping("/register")
    // public String registerUser(@ModelAttribute User user) {

    //     user.setPassword(passwordEncoder.encode(user.getPassword()));
    //     user.setRole("ROLE_EMPLOYEE");

    //     userRepository.save(user);

    //     return "redirect:/login";
    // }
    @GetMapping("/login")
     public String loginPage() {
    return "login";
}
}
