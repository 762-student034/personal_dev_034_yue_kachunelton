package com.example.demo.controller.Account;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.data.LoginForm;

@Controller
public class AuthController {

    @Autowired
    private HttpSession session;

    @GetMapping({"/login", "/"})
    public String loginPage(Model model) {
        session.invalidate();
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    @GetMapping("/logout")
    public String logout() {
        session.invalidate();
        return "redirect:/login";
    }
}
