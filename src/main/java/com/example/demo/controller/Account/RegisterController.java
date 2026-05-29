package com.example.demo.controller.Account;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.data.RegisterForm;
import com.example.demo.entity.Family;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.FamiliesRepository;
import com.example.demo.repository.UserRepository;

@Controller
public class RegisterController {

    @Autowired private UserRepository userRepo;
    @Autowired private FamiliesRepository familyRepo;
    @Autowired private Argon2PasswordEncoder passwordEncoder;

    @GetMapping("/user/new")
    public String registerParentForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "RegisterForm";
    }

    @PostMapping("/user/add")
    public String registerParent(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult result,
            Model model) {

        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            result.reject("passwordMismatch", "パスワードは一致していません");
        }
        if (userRepo.existsByEmail(form.getEmail())) {
            result.reject("emailExists", "登録済のメールアドレスです");
        }
        if (result.hasErrors()) {
            model.addAttribute("registerForm", form);
            return "RegisterForm";
        }

        Family family = new Family();
        familyRepo.save(family);

        User user = new User();
        user.setName(form.getName());
        user.setEmail(form.getEmail());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole("parent");
        user.setFamilyId(family.getId());
        user.setTotalPoints(0);
        userRepo.save(user);

        return "redirect:/login";
    }

    @GetMapping("/user/new/child")
    @PreAuthorize("hasRole('PARENT')")
    public String registerChildForm(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("loginUser", userDetails.getUser()); // ← 追加
        return "RegisterForm";
    }

    @PostMapping("/user/add/child")
    @PreAuthorize("hasRole('PARENT')")
    public String registerChild(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult result,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            result.reject("passwordMismatch", "パスワードは一致していません");
        }
        if (userRepo.existsByEmail(form.getEmail())) {
            result.reject("emailExists", "登録済のメールアドレスです");
        }
        if (result.hasErrors()) {
            model.addAttribute("registerForm", form);
            model.addAttribute("loginUser", userDetails.getUser());
            return "RegisterForm";
        }

        User child = new User();
        child.setName(form.getName());
        child.setEmail(form.getEmail());
        child.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        child.setRole("child");
        child.setFamilyId(userDetails.getFamilyId());
        child.setTotalPoints(0);
        userRepo.save(child);

        return "redirect:/tasks";
    }
}

