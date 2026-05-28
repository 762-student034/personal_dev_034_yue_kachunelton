package com.example.demo.controller.Task;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.component.FlashMessageHelper;
import com.example.demo.data.TaskForm;
import com.example.demo.entity.Category;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.TasksRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FuriganaService;

@Controller
@PreAuthorize("hasRole('PARENT')")
public class ParentTaskController {

	@Autowired
	private TasksRepository taskRepo;

	@Autowired
	private CategoryRepository categoryRepo;
	@Autowired
	private UserRepository userRepo;
	@Autowired
	private FuriganaService furiganaService;
	@Autowired
	private FlashMessageHelper flash;

	@GetMapping("/tasks/add")
	public String addForm(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();

		model.addAttribute("taskForm", new TaskForm());
		model.addAttribute("categories", categoryRepo.findAll());
		model.addAttribute("children",
				userRepo.findAllByFamilyIdAndRole(loginUser.getFamilyId(), "child"));
		model.addAttribute("loginUser", loginUser);

		return "taskForm";
	}

	@PostMapping("/tasks")
	public String create(
			RedirectAttributes ra,
			@Valid @ModelAttribute("taskForm") TaskForm form,
			BindingResult result,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();

		if (result.hasErrors()) {
			List<User> children = userRepo.findAllByFamilyIdAndRole(
					loginUser.getFamilyId(), "child");
			model.addAttribute("categories", categoryRepo.findAll());
			model.addAttribute("children", children);
			return "taskForm";
		}

		User child = userRepo.findById(form.getAssignedTo())
				.orElseThrow(() -> new RuntimeException("子どもが見つかりません"));

		if (!child.getFamilyId().equals(loginUser.getFamilyId())) {
			model.addAttribute("categories", categoryRepo.findAll());
			model.addAttribute("children",
					userRepo.findAllByFamilyIdAndRole(loginUser.getFamilyId(), "child"));
			model.addAttribute("error", "不正なアクセスです");
			return "taskForm";
		}

		Task task = new Task();
		task.setFamilyId(loginUser.getFamilyId());
		task.setCategoryId(form.getCategoryId());
		task.setAssignedTo(form.getAssignedTo()); // ← フォームから取得
		task.setCreatedBy(loginUser.getId());
		task.setTitle(form.getTitle());
		task.setDescription(form.getDescription());
		task.setDueDate(form.getDueDate());
		task.setPriority(form.getPriority());
		task.setStatus("pending");

		String hiragana = furiganaService.toHiragana(form.getTitle());
		task.setNameHiragana(hiragana);

		task.setPointValue(switch (form.getPriority()) {
		case "low" -> 1;
		case "medium" -> 2;
		case "high" -> 3;
		default -> 4;
		});

		taskRepo.save(task);
		flash.success(ra, "✅ タスク「" + task.getTitle() + "」を作成しました");
		return "redirect:/tasks";
	}

	@GetMapping("/tasks/edit/{id}")
	public String editTask(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Integer id,
			Model model) {

		User loginUser = userDetails.getUser();

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		TaskForm form = new TaskForm();
		form.setId(task.getId());
		form.setTitle(task.getTitle());
		form.setDescription(task.getDescription());
		form.setAssignedTo(task.getAssignedTo());
		form.setDueDate(task.getDueDate());
		form.setPriority(task.getPriority());
		form.setCategoryId(task.getCategoryId());
		form.setPointValue(task.getPointValue());
		form.setAssignedTo(task.getAssignedTo());

		model.addAttribute("taskForm", form);
		model.addAttribute("categories", categoryRepo.findAll());
		model.addAttribute("children",
				userRepo.findAllByFamilyIdAndRole(loginUser.getFamilyId(), "child"));

		return "taskForm";
	}

	@PostMapping("/tasks/edit/{id}")
	public String edit(
			@PathVariable Integer id,
			RedirectAttributes ra,
			@Valid @ModelAttribute("taskForm") TaskForm form,
			BindingResult result,
			Model model) {

		if (result.hasErrors()) {
			model.addAttribute("categories", categoryRepo.findAll());
			return "taskForm";
		}

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		task.setCategoryId(form.getCategoryId());
		task.setTitle(form.getTitle());
		task.setPriority(form.getPriority());
		task.setDescription(form.getDescription());
		task.setDueDate(form.getDueDate());
		String hiragana = furiganaService.toHiragana(form.getTitle());
		task.setNameHiragana(hiragana);

		switch (form.getPriority()) {
		case "low" -> task.setPointValue(1);
		case "medium" -> task.setPointValue(2);
		case "high" -> task.setPointValue(3);
		default -> task.setPointValue(1);
		}

		taskRepo.save(task);
		flash.success(ra, "✅ タスク「" + task.getTitle() + "」が編集しました");
		return "redirect:/tasks";
	}

	@PostMapping("/tasks/delete/{id}")
	public String delete(
			RedirectAttributes ra,
			@PathVariable Integer id,
			@AuthenticationPrincipal CustomUserDetails userDetails) {

		User loginUser = userDetails.getUser();

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Task not found"));

		if (!task.getFamilyId().equals(loginUser.getFamilyId())) {
			flash.error(ra, "❌ タスクが削除できませんでした");
			throw new AccessDeniedException("タスクが削除できませんでした");
		}

		taskRepo.delete(task);
		flash.success(ra, "✅ タスク「" + task.getTitle() + "」が削除しました");

		return "redirect:/tasks";
	}

	@GetMapping("/tasks/approve")
	public String transition(
			@RequestParam(required = false) Integer categoryId,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();

		List<Task> tasks = (categoryId != null)
				? taskRepo.findByStatusAndFamilyIdAndCategoryId("done", loginUser.getFamilyId(), categoryId)
				: taskRepo.findByStatusAndFamilyId("done", loginUser.getFamilyId());

		List<Category> categories = categoryRepo.findAll();
		Map<Integer, String> categoryMap = categories.stream()
				.collect(Collectors.toMap(Category::getId, Category::getName));

		model.addAttribute("tasks", tasks);
		model.addAttribute("categories", categories);
		model.addAttribute("categoryMap", categoryMap);
		model.addAttribute("selectedCategory", categoryId);

		return "approval";
	}

	@PostMapping("/tasks/approve/{id}")
	public String approve(
			RedirectAttributes ra,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Integer id) {

		User loginUser = userDetails.getUser();

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		if (!task.getFamilyId().equals(loginUser.getFamilyId())) {
			throw new AccessDeniedException("他の家族のタスクは承認できません");
		}

		User child = userRepo.findAllByFamilyIdAndRole(loginUser.getFamilyId(), "child")
				.stream()
				.findFirst()
				.orElseThrow(() -> new RuntimeException("子どもが見つかりません"));

		task.setStatus("approved");
		child.setTotalPoints(child.getTotalPoints() + task.getPointValue());

		taskRepo.save(task);
		userRepo.save(child);
		flash.success(ra, "✅ タスク「" + task.getTitle() + "」を承認しました");

		return "redirect:/tasks/approve";
	}

	@PostMapping("/tasks/reject/{id}")
	public String reject(
			RedirectAttributes ra,
			@PathVariable Integer id) {

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		task.setStatus("rejected");
		taskRepo.save(task);
		flash.success(ra, "✅ タスク「" + task.getTitle() + "」を却下しました");

		return "redirect:/tasks/approve";
	}
}
