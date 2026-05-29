package com.example.demo.controller.Account;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.component.FlashMessageHelper;
import com.example.demo.data.AccountEditForm;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.UserRepository;

@Controller
public class AccountEditController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private Argon2PasswordEncoder passwordEncoder;
    
    @Autowired
    private FlashMessageHelper flash;

    @GetMapping("/account/edit")
    public String editForm(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();

        if (!"parent".equals(loginUser.getRole())) {
            return "redirect:/tasks";
        }

        AccountEditForm form = new AccountEditForm();
        form.setName(loginUser.getName());
        form.setEmail(loginUser.getEmail());

        model.addAttribute("accountEditForm", form);
        model.addAttribute("loginUser", loginUser);
        return "accountEdit";
    }

    @PostMapping("/account/edit")
    public String edit(
    		RedirectAttributes ra,
            @Valid @ModelAttribute("accountEditForm") AccountEditForm form,
            BindingResult result,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();

        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            if (form.getPassword().length() < 8) {
                result.rejectValue("password", "size", "パスワードは8文字以上で入力してください");
            }
            if (!form.getPassword().equals(form.getPasswordConfirm())) {
                result.reject("passwordMismatch", "パスワードが一致していません");
            }
        }

        if (result.hasErrors()) {
            model.addAttribute("loginUser", loginUser);
            return "accountEdit";
        }

        userRepo.save(loginUser);
        flash.success(ra, "☑ アカウント更新しました");

        return "redirect:/account/edit?success";
    }
}