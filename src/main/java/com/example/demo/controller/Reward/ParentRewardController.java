package com.example.demo.controller.Reward;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.data.RewardForm;
import com.example.demo.entity.Reward;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.RewardsRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FuriganaService;

@Controller
@PreAuthorize("hasRole('PARENT')")
public class ParentRewardController {

    @Autowired
    private RewardsRepository rewardRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private FuriganaService furiganaService;

    @GetMapping("/rewards/new")
    public String createTransition(Model model) {
        model.addAttribute("rewardForm", new RewardForm());
        return "RewardForm";
    }

    @PostMapping("/rewards/create")
    public String create(
            @Valid @ModelAttribute("rewardForm") RewardForm form,
            BindingResult result,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();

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
    public String editTransition(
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
            BindingResult result) {

        if (result.hasErrors()) {
            return "RewardForm";
        }
        
        Reward reward = rewardRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("ごほうびが見つかりませんでした"));
        
        reward.setName(form.getName());
        reward.setPointCost(form.getPointCost());
        reward.setAvailability(form.getAvailability());
        reward.setStatus(form.getStatus());
        furiganaService.convertRewardToHiragana(reward);

        rewardRepo.save(reward);
        return "redirect:/rewards";
    }

    @PostMapping("/rewards/approve/{id}")
    public String approve(
            @PathVariable Integer id,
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
            @AuthenticationPrincipal CustomUserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User loginUser = userDetails.getUser();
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
