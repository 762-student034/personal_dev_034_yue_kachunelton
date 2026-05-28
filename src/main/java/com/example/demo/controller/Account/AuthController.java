package com.example.demo.controller.Account;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.data.LoginForm;

@Controller
public class AuthController {

    @Autowired
    private HttpSession session;

    @GetMapping({"/login", "/"})
    public String loginPage(
    		@RequestParam(required=false) String error,
    		Model model) {
        session.invalidate();
        if (error != null) {
            model.addAttribute("errorMessage", "メールアドレスまたはパスワードが正しくありません");
        }
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }
    
    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginForm form,
                        BindingResult result) {
        if (result.hasErrors()) {
            return "login";
        }
        return "forward:/login/auth";
    }

    @GetMapping("/logout")
    public String logout() {
        session.invalidate();
        return "redirect:/login";
    }
}
