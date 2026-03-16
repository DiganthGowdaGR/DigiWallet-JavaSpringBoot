package com.wallet.controller;

import com.wallet.model.User;
import com.wallet.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String showLogin(HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") != null) {
            return "redirect:/home";
        }

        if (!model.containsAttribute("enteredUsername")) {
            model.addAttribute("enteredUsername", "");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        RedirectAttributes redirectAttributes,
                        HttpSession session) {
        String normalizedUsername = normalizeUsername(username);

        if (normalizedUsername.isEmpty() || password == null || password.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Username and password are required.");
            redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
            return "redirect:/login";
        }

        Optional<User> existingUser = userRepository.findByUsername(normalizedUsername);
        if (existingUser.isEmpty() || !existingUser.get().getPassword().equals(password)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid username or password.");
            redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
            return "redirect:/login";
        }

        session.setAttribute("loggedInUser", normalizedUsername);
        return "redirect:/home";
    }

    @GetMapping("/register")
    public String showRegister(HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") != null) {
            return "redirect:/home";
        }

        if (!model.containsAttribute("enteredUsername")) {
            model.addAttribute("enteredUsername", "");
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("username") String username,
                           @RequestParam("password") String password,
                           @RequestParam("confirmPassword") String confirmPassword,
                           RedirectAttributes redirectAttributes) {
        String normalizedUsername = normalizeUsername(username);

        if (normalizedUsername.isEmpty() || password == null || password.isEmpty() || confirmPassword == null || confirmPassword.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "All fields are required.");
            redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
            return "redirect:/register";
        }

        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password and confirm password must match.");
            redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
            return "redirect:/register";
        }

        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Username already exists.");
            redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
            return "redirect:/register";
        }

        try {
            User user = new User();
            user.setUsername(normalizedUsername);
            user.setPassword(password);
            userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Username already exists.");
            redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
            return "redirect:/register";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Registration successful. Please login.");
        redirectAttributes.addFlashAttribute("enteredUsername", normalizedUsername);
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private String normalizeUsername(String username) {
        if (username == null) {
            return "";
        }
        return username.trim();
    }
}