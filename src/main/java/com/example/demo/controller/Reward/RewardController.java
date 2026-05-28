package com.example.demo.controller.Reward;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entity.Reward;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.RewardsRepository;
import com.example.demo.service.FuriganaService;

@Controller
public class RewardController {

    @Autowired
    private RewardsRepository rewardRepo;
    @Autowired
    private FuriganaService furiganaService;

    @GetMapping("/rewards")
    public String index(
    		HttpSession session,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();
        
	    String msg = (String) session.getAttribute("successMessage");
	    if (msg != null) {
	        model.addAttribute("successMessage", msg);
	        session.removeAttribute("successMessage");
	    }

        List<Reward> availableRewards;
        List<Reward> claimedRewards;
        List<Reward> approvedRewards =
                rewardRepo.findByFamilyIdAndStatus(loginUser.getFamilyId(), "approved");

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
        
        if ("child".equals(loginUser.getRole())) {
            List<List<Reward>> groups = List.of(
                approvedRewards,
                availableRewards,
                claimedRewards
            );

            for (List<Reward> group : groups) {
                furiganaService.convertRewardsToHiragana(group);
                rewardRepo.saveAll(group);
            }
        }


        model.addAttribute("availableRewards", availableRewards);
        model.addAttribute("claimedRewards", claimedRewards);
        model.addAttribute("approvedRewards", approvedRewards);

        return "rewards";
    }
}
