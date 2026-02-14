package com.example.employeemanagement.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.employeemanagement.entity.User;
import com.example.employeemanagement.repository.UserRepository;

@Controller
public class EmployeeController {

    private final UserRepository userRepository;

    public EmployeeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Authentication authentication, Model model) {

        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();

        model.addAttribute("user", user);

        return "employee-dashboard";
    }
}

