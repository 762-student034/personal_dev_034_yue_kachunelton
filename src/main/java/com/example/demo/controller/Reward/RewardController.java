package com.example.demo.controller.Reward;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entity.Reward;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.RewardsRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FuriganaService;

@Controller
public class RewardController {

    @Autowired
    private RewardsRepository rewardRepo;
    @Autowired
    private FuriganaService furiganaService;
    @Autowired
    private UserRepository userRepo;

    @GetMapping("/rewards")
    public String index(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();

        List<Reward> availableRewards;
        List<Reward> claimedRewards;
        List<Reward> approvedRewards =
                rewardRepo.findByFamilyIdAndStatus(loginUser.getFamilyId(), "approved");

        if ("parent".equals(loginUser.getRole())) {
            availableRewards = rewardRepo.findByFamilyId(loginUser.getFamilyId());
            claimedRewards   = rewardRepo.findByFamilyIdAndStatus(
                    loginUser.getFamilyId(), "claimed");
        } else {
            availableRewards = rewardRepo.findByFamilyIdAndAvailabilityAndStatusIn(
                    loginUser.getFamilyId(), "public", List.of("available", "rejected"));
            claimedRewards   = rewardRepo.findByFamilyIdAndAvailabilityAndStatusIn(
                    loginUser.getFamilyId(), "public", List.of("claimed"));
        }

        if ("child".equals(loginUser.getRole())) {
            List<List<Reward>> groups = List.of(approvedRewards, availableRewards, claimedRewards);
            for (List<Reward> group : groups) {
                furiganaService.convertRewardsToHiragana(group);
                rewardRepo.saveAll(group);
            }
        }

        Map<Integer, String> claimedByMap = claimedRewards.stream()
                .filter(r -> r != null && r.getClaimedBy() != null) 
                .collect(Collectors.toMap(
                    Reward::getId,
                    r -> userRepo.findById(r.getClaimedBy())
                                 .map(User::getName)
                                 .orElse("不明"),
                    (a, b) -> a
                ));

        model.addAttribute("claimedByMap", claimedByMap);

        model.addAttribute("availableRewards", availableRewards);
        model.addAttribute("claimedRewards",   claimedRewards);
        model.addAttribute("approvedRewards",  approvedRewards);
        model.addAttribute("claimedByMap",     claimedByMap);
        model.addAttribute("loginUser",        loginUser);
        return "rewards";
    }
}
