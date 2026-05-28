package com.example.demo.controller.Task;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.component.FlashMessageHelper;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.TasksRepository;
import com.example.demo.service.FuriganaService;

@Controller
@PreAuthorize("hasRole('CHILD')")
public class ChildTaskController {

	@Autowired
	private TasksRepository taskRepo;

	@Autowired
	private FlashMessageHelper flash;

	@Autowired
	private FuriganaService furiganaService;

	@GetMapping("/main")
	public String main(
			Model model,
			HttpSession session,
			@AuthenticationPrincipal CustomUserDetails userDetails) {

		User loginUser = userDetails.getUser();

		String msg = (String) session.getAttribute("successMessage");
		if (msg != null) {
			model.addAttribute("successMessage", msg);
			session.removeAttribute("successMessage");
		}

		List<Task> overdue = taskRepo.findSortedUnfinishedAndOverdue(loginUser.getFamilyId());
		List<Task> unfinished = taskRepo.findSortedUnfinished(loginUser.getFamilyId());
		List<Task> finished = taskRepo.findSortedFinished(loginUser.getFamilyId());

		Integer childId = loginUser.getId();
		overdue = overdue.stream()
				.filter(t -> t.getAssignedTo().equals(childId))
				.toList();
		unfinished = unfinished.stream()
				.filter(t -> t.getAssignedTo().equals(childId))
				.toList();
		finished = finished.stream()
				.filter(t -> t.getAssignedTo().equals(childId))
				.toList();

		if ("child".equals(loginUser.getRole())) {
			furiganaService.convertTasksToHiragana(overdue);
			furiganaService.convertTasksToHiragana(finished);
			furiganaService.convertTasksToHiragana(unfinished);
		}

		model.addAttribute("overdue", overdue);
		model.addAttribute("unfinished", unfinished);
		model.addAttribute("finished", finished);
		model.addAttribute("loginUser", loginUser);
		return "main";
	}

	@PostMapping("/tasks/done/{id}")
	@PreAuthorize("hasRole('CHILD')")
	public String completeTask(
			RedirectAttributes ra,
			@PathVariable Integer id) {

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		task.setStatus("done");
		taskRepo.save(task);
		flash.success(ra, "✅ タスクをたっせいしました");

		return "redirect:/main";
	}
}
