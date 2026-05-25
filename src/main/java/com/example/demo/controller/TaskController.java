package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.example.demo.data.TaskForm;
import com.example.demo.entity.Category;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.TasksRepository;
import com.example.demo.repository.UserRepository;

@Controller
@SessionAttributes("loginUser")
public class TaskController {

	@Autowired
	private TasksRepository taskRepo;
	@Autowired
	private CategoryRepository categoryRepo;
	@Autowired
	private UserRepository userRepo;

	@GetMapping("/tasks")
	public String index(
			@RequestParam(required = false) Integer categoryId,
			@SessionAttribute("loginUser") User loginUser,
			Model model) {

		if (loginUser == null) {
			return "redirect:/login";
		}
		// カテゴリフィルター
		List<Task> tasks;
		if (categoryId != null) {
			tasks = taskRepo.findByFamilyIdAndCategoryId(loginUser.getFamilyId(), categoryId);
		} else {
			tasks = taskRepo.findByFamilyId(loginUser.getFamilyId());
		}

		// カテゴリ名をMapで渡す（id → name）
		List<Category> categories = categoryRepo.findAll();
		Map<Integer, String> categoryMap = categories.stream()
				.collect(Collectors.toMap(Category::getId, Category::getName));

		model.addAttribute("tasks", tasks);
		model.addAttribute("categories", categories);
		model.addAttribute("categoryMap", categoryMap);
		model.addAttribute("selectedCategory", categoryId);
		model.addAttribute("loginUser", loginUser);

		return "tasks";
	}

	@GetMapping("/main")
	public String main(Model model,
			@ModelAttribute("loginUser") User loginUser) {
		if (loginUser == null)
			return "redirect:/login";

		List<Task> tasks = taskRepo.findByAssignedToAndStatusIn(loginUser.getId(), List.of("pending", "rejected"));
		model.addAttribute("tasks", tasks);
		model.addAttribute("loginUser", loginUser);
		return "main";
	}

	@GetMapping("/main/{id}")
	public String taskDetail(@PathVariable Integer id, Model model) {
		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));
		model.addAttribute("task", task);
		return "taskDetail";
	}

	@GetMapping("tasks/add")
	public String addTask(Model model) {
		model.addAttribute("taskForm", new TaskForm());
		model.addAttribute("categories", categoryRepo.findAll());
		return "taskForm";
	}

	@PostMapping("/tasks")
	public String create(
	        @Valid @ModelAttribute("taskForm") TaskForm form,
	        BindingResult result,
	        @SessionAttribute("loginUser") User loginUser,
	        Model model) {

	    if (result.hasErrors()) {
	        model.addAttribute("categories", categoryRepo.findAll());
	        return "taskForm";
	    }

	    User child = userRepo.findByFamilyIdAndRole(loginUser.getFamilyId(), "child");

	    Task task = new Task();
	    task.setFamilyId(loginUser.getFamilyId());
	    task.setCategoryId(form.getCategoryId());
	    task.setAssignedTo(child.getId());
	    task.setCreatedBy(loginUser.getId());
	    task.setTitle(form.getTitle());

	    switch (form.getPriority()) {
	        case "low" -> task.setPointValue(1);
	        case "medium" -> task.setPointValue(2);
	        case "high" -> task.setPointValue(3);
	        default -> task.setPointValue(1);
	    }

	    task.setStatus("pending");
	    task.setDescription(form.getDescription());
	    task.setDueDate(form.getDueDate());
	    task.setPriority(form.getPriority());

	    taskRepo.save(task);

	    return "redirect:/tasks";
	}


	@GetMapping("/tasks/edit/{id}")
	public String editTask(
			@PathVariable Integer id,
			Model model) {
		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		TaskForm form = new TaskForm();
		form.setId(task.getId());
		form.setTitle(task.getTitle());
		form.setDescription(task.getDescription());
		form.setDueDate(task.getDueDate());
		form.setPriority(task.getPriority());
		form.setCategoryId(task.getCategoryId());
		form.setPointValue(task.getPointValue());

		model.addAttribute("taskForm", form);
		model.addAttribute("categories", categoryRepo.findAll());

		return "taskForm";
	}

	@PostMapping("/tasks/edit/{id}")
	public String edit(
			@PathVariable Integer id,
			@Valid @ModelAttribute("taskForm") TaskForm form,
			BindingResult result,
			@ModelAttribute("loginUser") User loginUser,
			Model model) {
		if (result.hasErrors()) {
			model.addAttribute("categories", categoryRepo.findAll());
			for (ObjectError r : result.getAllErrors()) {
				System.out.println(r);
			}
			return "taskForm";
		}

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		task.setCategoryId(form.getCategoryId());
		task.setTitle(form.getTitle());
		task.setPriority(form.getPriority());
		task.setDescription(form.getDescription());
		task.setDueDate(form.getDueDate());
		switch (form.getPriority()) {
		case "low" -> task.setPointValue(1);
		case "medium" -> task.setPointValue(2);
		case "high" -> task.setPointValue(3);
		default -> task.setPointValue(1);
		}

		taskRepo.save(task);

		return "redirect:/tasks";
	}

	@PostMapping("/tasks/delete/{id}")
	public String delete(@PathVariable Integer id,
			@ModelAttribute("loginUser") User loginUser
			) {
		if (loginUser == null) {
			return "redirect:/login";
		}

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("Task not found"));

		if (!task.getFamilyId().equals(loginUser.getFamilyId())) {
			throw new RuntimeException("You cannot delete this task");
		}

		taskRepo.delete(task);

		return "redirect:/tasks";
	}

	//達成
	@PostMapping("/tasks/done/{id}")
	public String completeTask(@PathVariable Integer id) {
		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		task.setStatus("done");
		taskRepo.save(task);

		return "redirect:/main";
	}

	@GetMapping("/tasks/approve")
	public String transition(
			@RequestParam(required = false) Integer categoryId,
			@SessionAttribute("loginUser") User loginUser,
			Model model) {
		if (loginUser == null) {
			return "redirect:/login";
		}

		List<Task> tasks;
		if (categoryId != null) {
			tasks = taskRepo.findByStatusAndFamilyIdAndCategoryId("Done".toLowerCase(), loginUser.getFamilyId(),
					categoryId);
		} else {
			tasks = taskRepo.findByStatusAndFamilyId("Done".toLowerCase(), loginUser.getFamilyId());
		}

		// カテゴリ名をMapで渡す（id → name）
		List<Category> categories = categoryRepo.findAll();
		Map<Integer, String> categoryMap = categories.stream()
				.collect(Collectors.toMap(Category::getId, Category::getName));

		model.addAttribute("tasks", tasks);
		model.addAttribute("categories", categories);
		model.addAttribute("categoryMap", categoryMap);
		model.addAttribute("selectedCategory", categoryId);
		model.addAttribute("loginUser", loginUser);

		return "approval";
	}

	@PostMapping("/tasks/approve/{id}")
	public String approve(
			@SessionAttribute("loginUser") User loginUser,
			@PathVariable Integer id,
			Model model) {

		if (loginUser == null) {
			return "redirect:/login";
		}

		Task task = taskRepo.findById(id).orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));
		User child = userRepo.findByFamilyIdAndRole(loginUser.getFamilyId(), "child");

		task.setStatus("approved");
		Integer totalPoints = child.getTotalPoints();
		totalPoints += task.getPointValue();

		child.setTotalPoints(totalPoints);

		taskRepo.save(task);
		userRepo.save(child);

		return "redirect:/tasks/approve";
	}

	@PostMapping("/tasks/reject/{id}")
	public String reject(
			@SessionAttribute("loginUser") User loginUser,
			@PathVariable Integer id,
			Model model) {

		if (loginUser == null) {
			return "redirect:/login";
		}
		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

		task.setStatus("rejected");

		taskRepo.save(task);

		return "redirect:/tasks/approve";
	}

}
