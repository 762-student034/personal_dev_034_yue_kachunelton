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
import org.springframework.web.bind.annotation.SessionAttributes;

import com.example.demo.data.LoginForm;
import com.example.demo.data.RegisterForm;
import com.example.demo.entity.Family;
import com.example.demo.entity.User;
import com.example.demo.repository.FamiliesRepository;
import com.example.demo.repository.UserRepository;

@Controller
@SessionAttributes("loginUser")
public class AccountController {
	
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private FamiliesRepository familyRepo;
	@Autowired
	private Argon2PasswordEncoder passwordEncoder;
	@Autowired
	private HttpSession session;
	
	
    @ModelAttribute("loginUser")
    public User setUpLoginUser() {
        return new User();  // ← これが必要
    }

    //ログイン
	@GetMapping({"/login", "/"})
	public String index(
			Model model
			) {
		session.invalidate();
	    model.addAttribute("loginForm", new LoginForm());
		return "login";
	}
	
	@PostMapping("/login")
	public String login(
	        @Valid @ModelAttribute("loginForm") LoginForm form,
	        BindingResult result,
	        @ModelAttribute("loginUser") User loginUser, 
	        Model model,
	        HttpSession session
	) {
	    User user = userRepo.findByEmail(form.getEmail());

	    User child = null;
	    if (user != null) {
	        child = userRepo.findByFamilyIdAndRole(user.getFamilyId(), "child");
	    }

	    if (user == null) {
	        model.addAttribute("error", "ユーザー名またはパスワードが違います");
	        return "login";
	    }

	    if (!passwordEncoder.matches(form.getPassword(), user.getPasswordHash())) {
	        model.addAttribute("error", "ユーザー名またはパスワードが違います");
	        return "login";
	    }

	    loginUser.setName(user.getName());
	    loginUser.setId(user.getId());
	    loginUser.setFamilyId(user.getFamilyId());
	    loginUser.setRole(user.getRole());
	    loginUser.setTotalPoints(user.getTotalPoints());

	    if ("parent".equals(user.getRole())) {
	        if (child == null) {
	            return "redirect:/user/new/child";
	        }
	        return "redirect:/tasks";
	    }

	    return "redirect:/main";
	}
	
    //新規登録
	@GetMapping("/user/new")
	public String registerform(Model model, HttpSession session) {
	    model.addAttribute("registerForm", new RegisterForm());

	    User loginUser = (User) session.getAttribute("loginUser");
	    model.addAttribute("loginUser", loginUser); // ← 追加

	    return "RegisterForm";
	}
    
    @GetMapping("/user/new/child")
    public String registerFormChild(
    		Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("loginUser", session.getAttribute("loginUser"));
        return "RegisterForm";
    }
    
    @PostMapping("/user/add")
    public String register(
    		@Valid @ModelAttribute("registerForm") RegisterForm form,
			BindingResult result,
			Model model) {
		System.out.println("開始します");

		if (!form.getPassword().equals(form.getPasswordConfirm())) {
			System.out.println("パスワードは一致していません");

			result.reject("passwordMismatch", "パスワードは一致していません");
		}

		if (userRepo.existsByEmail(form.getEmail())) {
			System.out.println("登録済のメールアドレスです");

			result.reject("emailExists", "登録済のメールアドレスです");
		}

		if (result.hasErrors()) {
			System.out.println("エラー出力します");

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

		
		System.out.println("作りました");
		userRepo.save(user);
		System.out.println("登録しました");

		
		return "redirect:/login";
    }
    
    @PostMapping("/user/add/child")
    public String registerChild(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult result,
            HttpSession session,
            Model model) {

        User loginUser = (User) session.getAttribute("loginUser");

        if (loginUser == null || !"parent".equals(loginUser.getRole())) {
            return "redirect:/login";
        }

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

        String hashedPassword = passwordEncoder.encode(form.getPassword());

        User child = new User();
        child.setName(form.getName());
        child.setEmail(form.getEmail());
        child.setPasswordHash(hashedPassword);
        child.setRole("child");
        child.setFamilyId(loginUser.getFamilyId()); // 親のfamily_id
        child.setTotalPoints(0);

        userRepo.save(child);

        return "redirect:/tasks";
    }
    
    @GetMapping("/logout")
    public String logout() {
    	session.invalidate();
    	return "redirect:/login";
    }

    
    
}
