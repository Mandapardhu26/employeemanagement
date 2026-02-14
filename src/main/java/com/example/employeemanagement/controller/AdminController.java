package com.example.employeemanagement.controller;

import java.io.File;
import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.employeemanagement.entity.User;
import com.example.employeemanagement.repository.UserRepository;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin-dashboard";
    }

    @GetMapping("/admin/add-user")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        return "add-user";
    }

   @PostMapping("/admin/add-user")
public String addUser(@ModelAttribute User user,
                      @RequestParam("photo") MultipartFile file)
        throws IOException {

    // Save uploads in project root folder
    String uploadDir = System.getProperty("user.dir") + "/uploads/";
    File uploadFolder = new File(uploadDir);

    if (!uploadFolder.exists()) {
        uploadFolder.mkdirs();
    }

    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
    file.transferTo(new File(uploadDir + fileName));

    user.setPhotoPath(fileName);
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setRole("ROLE_EMPLOYEE");

    userRepository.save(user);

    return "redirect:/admin/dashboard";
}


    @GetMapping("/admin/delete/{id}")
    public String deleteUser(@PathVariable Long id, Authentication authentication) {

        User user = userRepository.findById(id).orElseThrow();

        if (user.getUsername().equals(authentication.getName())) {
            return "redirect:/admin/dashboard";
        }

        userRepository.delete(user);
        return "redirect:/admin/dashboard";
    }
    @GetMapping("/admin/edit/{id}")
public String showEditForm(@PathVariable Long id, Model model) {
    User user = userRepository.findById(id).orElseThrow();
    model.addAttribute("user", user);
    return "edit-user";
}

    @PostMapping("/admin/update/{id}")
public String updateUser(@PathVariable Long id,
                         @ModelAttribute User updatedUser,
                         @RequestParam("photo") MultipartFile file)
        throws IOException {

    User existingUser = userRepository.findById(id).orElseThrow();

    existingUser.setUsername(updatedUser.getUsername());
    existingUser.setFullName(updatedUser.getFullName());
    existingUser.setEmail(updatedUser.getEmail());
    existingUser.setAddress(updatedUser.getAddress());
    existingUser.setSalary(updatedUser.getSalary());
    existingUser.setEmployeeType(updatedUser.getEmployeeType());
    existingUser.setRole(updatedUser.getRole());

    // Update password only if entered
    if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
        existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
    }

    // Update photo if new file selected
    if (!file.isEmpty()) {

        String uploadDir = System.getProperty("user.dir") + "/uploads/";
        File uploadFolder = new File(uploadDir);

        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        file.transferTo(new File(uploadDir + fileName));

        existingUser.setPhotoPath(fileName);
    }

    userRepository.save(existingUser);

    return "redirect:/admin/dashboard";
      }