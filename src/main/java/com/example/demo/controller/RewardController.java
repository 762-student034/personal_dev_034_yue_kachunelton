package com.example.demo.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.data.RewardForm;
import com.example.demo.entity.Reward;
import com.example.demo.entity.User;
import com.example.demo.repository.RewardsRepository;
import com.example.demo.repository.UserRepository;

@Controller
@SessionAttributes("loginUser")
public class RewardController {

	@Autowired
	private RewardsRepository rewardRepo;
	@Autowired
	private UserRepository userRepo;

	@GetMapping("/rewards")
	public String index(
			@SessionAttribute("loginUser") User loginUser,
			Model model) {
		if (loginUser == null) {
			return "redirect:/login";
		}

		List<Reward> availableRewards;
		List<Reward> claimedRewards;
		List<Reward> approvedRewards = rewardRepo.findByFamilyIdAndStatus(loginUser.getFamilyId(), "approved");

		if (loginUser.getRole().equals("parent")) {
			availableRewards = rewardRepo.findByFamilyId(loginUser.getFamilyId());
			claimedRewards = rewardRepo.findByFamilyIdAndStatus(
					loginUser.getFamilyId(), "claimed");
		} else {
			availableRewards = rewardRepo.findByFamilyIdAndAvailabilityAndStatusIn(
					loginUser.getFamilyId(), "public", List.of("available", "rejected"));
			claimedRewards = rewardRepo.findByFamilyIdAndAvailabilityAndStatusIn(
					loginUser.getFamilyId(), "public", List.of("claimed"));
		}

		model.addAttribute("availableRewards", availableRewards);
		model.addAttribute("claimedRewards", claimedRewards);
		model.addAttribute("approvedRewards", approvedRewards);

		return "rewards";
	}

	@GetMapping("/rewards/new")
	public String create_transition(
			@Valid @ModelAttribute("rewardForm") RewardForm form,
			BindingResult result,
			Model model) {

		model.addAttribute("rewardForm", form);
		return "RewardForm";
	}
	
	@PostMapping("/rewards/create")
	public String create(
			@Valid @ModelAttribute("rewardForm") RewardForm form,
			BindingResult result,
	        @SessionAttribute("loginUser") User loginUser,
			Model model) {

		model.addAttribute("rewardForm", form);
		
		Reward reward = new Reward();
		
		reward.setFamilyId(loginUser.getFamilyId());
		reward.setName(form.getName());
		reward.setPointCost(form.getPointCost());
		reward.setAvailability(form.getAvailability());
		reward.setStatus(form.getStatus());
		
		rewardRepo.save(reward);
		return "redirect:/rewards";
	}

	@GetMapping("/rewards/edit/{id}")
	public String edit_transition(
			@PathVariable Integer id,
			Model model) {

		Reward reward = rewardRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("ごほうびが見つかりませんでした"));

		RewardForm form = new RewardForm();
		form.setId(reward.getId());
		form.setName(reward.getName());
		form.setPointCost(reward.getPointCost());
		form.setAvailability(reward.getAvailability());
		form.setStatus(reward.getStatus());

		model.addAttribute("rewardForm", form);
		
		return "RewardForm";
	}
	
	@PostMapping("/rewards/edit/{id}")
	public String edit(
	        @PathVariable Integer id,
	        @Valid @ModelAttribute("rewardForm") RewardForm form,
	        BindingResult result,
	        Model model) {

	    if (result.hasErrors()) {
	        return "rewardForm";
	    }

	    Reward reward = rewardRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("ごほうびが見つかりませんでした"));

	    reward.setName(form.getName());
	    reward.setPointCost(form.getPointCost());
	    reward.setAvailability(form.getAvailability());
	    reward.setStatus(form.getStatus());

	    rewardRepo.save(reward);

	    return "redirect:/rewards";
	}


	@PostMapping("/rewards/claim/{id}")
	public String claimReward(
			@PathVariable Integer id,
			@SessionAttribute("loginUser") User loginUser,
			Model model) {

		Reward reward = rewardRepo.findById(id).orElse(null);

		if (reward == null) {
			model.addAttribute("error", "ごほうびが見つかりません");
			return "redirect:/rewards";
		}

		if (reward.getPointCost() > loginUser.getTotalPoints()) {
			model.addAttribute("error", "ポイントが足りません");

			List<Reward> rewards = rewardRepo.findByFamilyId(loginUser.getFamilyId());
			model.addAttribute("rewards", rewards);
			model.addAttribute("loginUser", loginUser);

			return "rewards";
		}

		reward.setStatus("claimed");
		loginUser.setTotalPoints(loginUser.getTotalPoints() - reward.getPointCost());
		model.addAttribute("success", "ごほうびを申請しました");
		rewardRepo.save(reward);

		return "redirect:/rewards";
	}

	@PostMapping("/rewards/approve/{id}")
	public String approve(
			@PathVariable Integer id,
			@SessionAttribute("loginUser") User loginUser,
			RedirectAttributes redirectAttributes) {

		Reward reward = rewardRepo.findById(id).orElse(null);

		if (reward == null) {
			redirectAttributes.addFlashAttribute("error", "ごほうびが見つかりません");
			return "redirect:/rewards";
		}

		reward.setStatus("approved");
		rewardRepo.save(reward);

		redirectAttributes.addFlashAttribute("success", "ごほうびを承認しました");

		return "redirect:/rewards";
	}

	@PostMapping("/rewards/reject/{id}")
	public String reject(
			@PathVariable Integer id,
			@SessionAttribute("loginUser") User loginUser,
			RedirectAttributes redirectAttributes) {

		Reward reward = rewardRepo.findById(id).orElse(null);

		if (reward == null) {
			redirectAttributes.addFlashAttribute("error", "ごほうびが見つかりません");
			return "redirect:/rewards";
		}

		loginUser.setTotalPoints(loginUser.getTotalPoints() + reward.getPointCost());
		userRepo.save(loginUser);

		reward.setStatus("rejected");
		rewardRepo.save(reward);

		redirectAttributes.addFlashAttribute("success", "ごほうびを却下しました");

		return "redirect:/rewards";
	}

	@PostMapping("/rewards/complete/{id}")
	public String complete(
			@PathVariable Integer id,
			@SessionAttribute("loginUser") User loginUser,
			RedirectAttributes redirectAttributes) {

		Reward reward = rewardRepo.findById(id).orElse(null);

		if (reward == null) {
			redirectAttributes.addFlashAttribute("error", "ごほうびが見つかりません");
			return "redirect:/rewards";
		}

		reward.setStatus("available");
		rewardRepo.save(reward);

		redirectAttributes.addFlashAttribute("success", "ごほうびを更新しました");

		return "redirect:/rewards";
	}

	@PostMapping("/rewards/delete/{id}")
	public String delete(
			@PathVariable Integer id,
			RedirectAttributes redirectAttributes) {
		Reward reward = rewardRepo.findById(id).orElse(null);
		if (reward == null) {
			redirectAttributes.addFlashAttribute("error", "ごほうびが見つかりません");
			return "redirect:/rewards";
		}
		rewardRepo.delete(reward);

		redirectAttributes.addFlashAttribute("success", "ごほうびを削除しました");

		return "redirect:/rewards";
	}
}
