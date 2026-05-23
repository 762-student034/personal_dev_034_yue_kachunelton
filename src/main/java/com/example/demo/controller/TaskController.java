package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
	private HttpSession session;
	@Autowired
	private TasksRepository taskRepo;
	@Autowired
	private CategoryRepository categoryRepo;
	@Autowired 
	private UserRepository userRepo;
	
	@GetMapping("/tasks")
	public String index(
	        @RequestParam(required = false) Integer categoryId,
	        Model model,
	        HttpSession session) {

	    User loginUser = (User) session.getAttribute("loginUser");
	    if (loginUser == null) return "redirect:/login";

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
	public String main(Model model, HttpSession session) {
	    User loginUser = (User) session.getAttribute("loginUser");
	    if (loginUser == null) return "redirect:/login";

	    List<Task> tasks = taskRepo.findByAssignedTo(loginUser.getId());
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
			Model model
			) {
		
		
	    User loginUser = (User) session.getAttribute("loginUser");
	    User child = userRepo.findByFamilyIdAndRole(loginUser.getFamilyId(), "child");
		Task task = new Task();
		
	    if (result.hasErrors()) {
	        model.addAttribute("categories", categoryRepo.findAll());
	        model.addAttribute("taskForm", form);
	        return "taskForm";
	    }
		
		task.setFamilyId(loginUser.getFamilyId());
		task.setCategoryId(form.getCategoryId());
		task.setAssignedTo(child.getId());
		task.setCreatedBy(loginUser.getId());
		task.setTitle(form.getTitle());
		task.setPointValue(form.getPointValue());
		task.setDescription(form.getDescription());
		task.setDueDate(form.getDueDate());
		taskRepo.save(task);
		
		return "redirect:/tasks";
	}
	
	@GetMapping("/tasks/edit/{id}")
	public String editTask(
	        @PathVariable Integer id,
	        Model model
	) {
	    Task task = taskRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

	    TaskForm form = new TaskForm();
	    form.setId(task.getId());
	    form.setTitle(task.getTitle());
	    form.setDescription(task.getDescription());
	    form.setDueDate(task.getDueDate());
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
	        Model model
	) {
	    if (result.hasErrors()) {
	        model.addAttribute("categories", categoryRepo.findAll());
	        return "taskForm";
	    }

	    Task task = taskRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

	    task.setCategoryId(form.getCategoryId());
	    task.setTitle(form.getTitle());
	    task.setPointValue(form.getPointValue());
	    task.setDescription(form.getDescription());
	    task.setDueDate(form.getDueDate());

	    taskRepo.save(task);

	    return "redirect:/tasks";
	}

	
	@PostMapping("/tasks/delete/{id}")
	public String delete(@PathVariable Integer id) {

	    User loginUser = (User) session.getAttribute("loginUser");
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

	    task.setStatus("pending"); // pendingからdoneへ変更
	    taskRepo.save(task);

	    return "redirect:/main";
	}



	
}
