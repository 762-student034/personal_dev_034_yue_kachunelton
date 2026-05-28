package com.example.demo.controller.Reward;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.component.FlashMessageHelper;
import com.example.demo.entity.Reward;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.RewardsRepository;
import com.example.demo.repository.UserRepository;

@Controller
@PreAuthorize("hasRole('CHILD')")
public class ChildRewardController {

    @Autowired
    private RewardsRepository rewardRepo;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private FlashMessageHelper flash;

    @PostMapping("/rewards/claim/{id}")
    public String claimReward(
    		RedirectAttributes ra,
            @PathVariable Integer id,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();
        Reward reward = rewardRepo.findById(id).orElse(null);

        if (reward == null) {
            model.addAttribute("error", "ごほうびが見つかりません");
            return "redirect:/rewards";
        }

        if (!reward.getFamilyId().equals(loginUser.getFamilyId())) {
            model.addAttribute("error", "他の家族のごほうびは申請できません");
            return "redirect:/rewards";
        }

        if (reward.getPointCost() > loginUser.getTotalPoints()) {
            model.addAttribute("error", "ポイントが足りません");

            List<Reward> rewards = rewardRepo.findByFamilyId(loginUser.getFamilyId());
            model.addAttribute("rewards", rewards);

            return "rewards";
        }

        reward.setStatus("claimed");
        loginUser.setTotalPoints(loginUser.getTotalPoints() - reward.getPointCost());

        rewardRepo.save(reward);
        userRepo.save(loginUser);
		flash.success(ra, "✅ ごほうびのきょうかをききました。すこしまちましょう");
        return "redirect:/rewards";
    }
}
