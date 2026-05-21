package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.data.LoginForm;
import com.example.demo.data.RegisterForm;
import com.example.demo.entity.Family;
import com.example.demo.entity.User;
import com.example.demo.repository.FamilyRepository;
import com.example.demo.repository.UserRepository;

@Controller
public class AccountController {
	
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private FamilyRepository familyRepo;
	@Autowired
	private Argon2PasswordEncoder passwordEncoder;

    
    //ログイン
	@GetMapping({"/login", "/"})
	public String index(
			Model model
			) {
	    model.addAttribute("loginForm", new LoginForm());
		return "login";
	}
	
    @PostMapping("/login")
    public String login(
    		@Valid @ModelAttribute("loginForm") LoginForm form,
			BindingResult result,
			Model model,
            HttpSession session
    ) {
        User user = userRepo.findByEmail(form.getEmail());

        if (user == null) {
            model.addAttribute("error", "ユーザー名またはパスワードが違います");
            return "login";
        }

        if (!passwordEncoder.matches(form.getPassword(), user.getPasswordHash())) {
            model.addAttribute("error", "ユーザー名またはパスワードが違います");
            return "login";
        }

        session.setAttribute("loginUser", user.getName());

        if ("parent".equals(user.getRole())) {
            return "redirect:/tasks";
        }

        // 子供ユーザーならメインへ
        return "redirect:/main";
    }
	
    //新規登録
    @GetMapping("/user/new")
    public String registerform(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "RegisterForm";
    }
    
    @PostMapping("/user/add")
    public String register(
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
			model.addAttribute("errors", result.getAllErrors());
			return "RegisterForm";
		}

		//処理
		String hashedPassword = passwordEncoder.encode(form.getPassword());

		Family family = new Family();
		familyRepo.save(family);
		
		User user = new User();
		user.setName(form.getName());
		user.setEmail(form.getEmail());
		user.setPasswordHash(hashedPassword);
		user.setRole(form.getRole());
		user.setFamilyId(family.getId()); 
		user.setTotalPoints(0);

		userRepo.save(user);
		
		return "login";
    }
    
    
}
