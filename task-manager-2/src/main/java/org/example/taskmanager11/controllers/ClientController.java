package org.example.taskmanager11.controllers;

import jakarta.servlet.http.HttpSession;
import org.example.taskmanager11.services.ClientService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String login,
                           @RequestParam String password,
                           Model model) {
        try {
            clientService.addClient(login, password);
            model.addAttribute("successMessage", "Registration successful. Please login.");
            return "login";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String login,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        if (clientService.checkClient(login, password)) {
            session.setAttribute("login", login);
            return "redirect:/";
        } else {
            model.addAttribute("errorMessage", "Invalid login or password");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("login");
        return "redirect:/login";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(@RequestParam(required = false) String error,
                                     @RequestParam(required = false) String success,
                                     Model model) {
        if (error != null) model.addAttribute("errorMessage", error);
        if (success != null) model.addAttribute("successMessage", success);
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 HttpSession session) {
        String login = (String) session.getAttribute("login");
        if (login == null) {
            return "redirect:/login";
        }

        String result = clientService.changePassword(login, oldPassword, newPassword);
        if ("SUCCESS".equals(result)) {
            return "redirect:/change-password?success=Password+changed+successfully";
        } else {
            return "redirect:/change-password?error=" + result.replace(" ", "+");
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String login,
                                 @RequestParam String newPassword,
                                 Model model) {
        String result = clientService.resetPassword(login, newPassword);
        if ("SUCCESS".equals(result)) {
            model.addAttribute("successMessage", "Password reset successfully. Please login.");
            return "login";
        } else {
            model.addAttribute("errorMessage", result);
            return "forgot-password";
        }
    }
}
