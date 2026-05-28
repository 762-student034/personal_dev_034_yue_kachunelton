package com.example.demo.controller.Account;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.data.AccountEditForm;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.UserRepository;

@Controller
@RequestMapping("/account/child")
public class ChildManageController {

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private Argon2PasswordEncoder passwordEncoder;

	@GetMapping
	public String list(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();
		if (!"parent".equals(loginUser.getRole())) {
			return "redirect:/tasks";}

		List<User> children = userRepo.findAllByFamilyIdAndRole(
				loginUser.getFamilyId(), "child");

		model.addAttribute("children", children);
		model.addAttribute("loginUser", loginUser);
		return "childManage";
	}

	@GetMapping("/edit/{id}")
	public String editForm(
			@PathVariable Integer id,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();
		if (!"parent".equals(loginUser.getRole()))
			return "redirect:/tasks";

		User child = userRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		if (!child.getFamilyId().equals(loginUser.getFamilyId())) {
			return "redirect:/account/child";
		}

		AccountEditForm form = new AccountEditForm();
		form.setName(child.getName());
		form.setEmail(child.getEmail());

		model.addAttribute("accountEditForm", form);
		model.addAttribute("child", child);
		model.addAttribute("loginUser", loginUser);
		return "childEdit";
	}

	@PostMapping("/edit/{id}")
	public String edit(
			@PathVariable Integer id,
			@Valid @ModelAttribute("accountEditForm") AccountEditForm form,
			BindingResult result,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();
		if (!"parent".equals(loginUser.getRole()))
			return "redirect:/tasks";

		User child = userRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		if (!child.getFamilyId().equals(loginUser.getFamilyId())) {
			return "redirect:/account/child";
		}

		if (form.getPassword() != null && !form.getPassword().isBlank()) {
			if (!form.getPassword().equals(form.getPasswordConfirm())) {
				result.reject("passwordMismatch", "パスワードが一致していません");
			}
		}

		User existing = userRepo.findByEmail(form.getEmail());
		if (existing != null && !existing.getId().equals(child.getId())) {
			result.rejectValue("email", "emailExists", "このメールアドレスは既に使われています");
		}

		if (result.hasErrors()) {
			model.addAttribute("child", child);
			model.addAttribute("loginUser", loginUser);
			return "childEdit";
		}

		child.setName(form.getName());
		child.setEmail(form.getEmail());

		if (form.getPassword() != null && !form.getPassword().isBlank()) {
			child.setPasswordHash(passwordEncoder.encode(form.getPassword()));
		}

		userRepo.save(child);
		return "redirect:/account/child?success";
	}

	@PostMapping("/delete/{id}")
	public String delete(
			@PathVariable Integer id,
			@AuthenticationPrincipal CustomUserDetails userDetails) {

		User loginUser = userDetails.getUser();
		if (!"parent".equals(loginUser.getRole()))
			return "redirect:/tasks";

		User child = userRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("ユーザーが見つかりません"));

		if (!child.getFamilyId().equals(loginUser.getFamilyId())) {
			return "redirect:/account/child";
		}

		userRepo.delete(child);
		return "redirect:/account/child?deleted";
	}
}