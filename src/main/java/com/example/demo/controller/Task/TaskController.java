package com.example.demo.controller.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Category;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.TasksRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FuriganaService;
import com.example.demo.service.TaskUtil;

@Controller
public class TaskController {

	@Autowired
	private TasksRepository taskRepo;
	@Autowired
	private CategoryRepository categoryRepo;
	
	@Autowired
	private TaskUtil taskUtil;
	
	@Autowired
	private UserRepository userRepo;
	
	@Autowired
	private FuriganaService furiganaService;
	
	@GetMapping("/tasks")
	public String index(
	        HttpSession session,
    		RedirectAttributes ra,
	        @RequestParam(required = false) Integer categoryId,
	        @RequestParam(required = false) String sortBy,
	        @AuthenticationPrincipal CustomUserDetails userDetails,
	        Model model) {

	    User loginUser = userDetails.getUser();
	    Integer familyId = loginUser.getFamilyId();

	    String msg = (String) session.getAttribute("successMessage");
	    if (msg != null) {
	        model.addAttribute("successMessage", msg);
	        session.removeAttribute("successMessage");
	    }


	    List<Task> allTasks = taskRepo.findSorted(familyId);
	    
	    if (loginUser.getRole().equals("child")) {
	        Integer childId = loginUser.getId();
	        allTasks = allTasks.stream()
	                .filter(t -> t.getAssignedTo().equals(childId))
	                .toList();
	    }

	    if (loginUser.getRole().equals("child")) {
	        furiganaService.convertTasksToHiragana(allTasks);
	    }

	    if (categoryId != null) {
	        allTasks = allTasks.stream()
	                .filter(t -> t.getCategoryId().equals(categoryId))
	                .toList();
	    }

	    if (sortBy != null) {
	        allTasks = taskUtil.sortTasks(allTasks, sortBy);
	    }

	    LocalDate today = LocalDate.now();

	    List<Task> overdueTasks = allTasks.stream()
	            .filter(t -> "pending".equals(t.getStatus()))
	            .filter(t -> {
	                LocalDate due = t.getDueDate();
	                return due != null && due.isBefore(today);
	            })
	            .toList();

	    List<Task> unfinishedTasks = allTasks.stream()
	            .filter(t -> "pending".equals(t.getStatus()))
	            .filter(t -> {
	                LocalDate due = t.getDueDate();
	                return due == null || !due.isBefore(today);
	            })
	            .toList();

	    List<Task> finishedTasks = allTasks.stream()
	            .filter(t -> "done".equals(t.getStatus()) || "approved".equals(t.getStatus()))
	            .toList();

	    List<Category> categories = categoryRepo.findAll();
	    Map<Integer, String> categoryMap = categories.stream()
	            .collect(Collectors.toMap(Category::getId, Category::getName));

	    Map<Integer, String> childMap = userRepo
	            .findAllByFamilyIdAndRole(loginUser.getFamilyId(), "child")
	            .stream()
	            .collect(Collectors.toMap(User::getId, User::getName));

	    model.addAttribute("childMap", childMap);

	    model.addAttribute("overdueTasks", overdueTasks);
	    model.addAttribute("unfinishedTasks", unfinishedTasks);
	    model.addAttribute("finishedTasks", finishedTasks);
	    model.addAttribute("categories", categories);
	    model.addAttribute("categoryMap", categoryMap);
	    model.addAttribute("childMap", childMap); 
	    model.addAttribute("selectedCategory", categoryId);
	    model.addAttribute("sortBy", sortBy);
	    model.addAttribute("loginUser", loginUser);

	    return "tasks";

	}


	@GetMapping("/main/{id}")
	public String detail(
			@PathVariable Integer id,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		User loginUser = userDetails.getUser();

		Task task = taskRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("タスクが見つかりません"));

		if (!task.getFamilyId().equals(loginUser.getFamilyId())) {
			throw new AccessDeniedException("他の家族のタスクは閲覧できません");
		}

		List<Category> categories = categoryRepo.findAll();
		Map<Integer, String> categoryMap = categories.stream()
				.collect(Collectors.toMap(Category::getId, Category::getName));

		model.addAttribute("task", task);
		model.addAttribute("categoryMap", categoryMap);

		return "taskDetail";
	}
}
