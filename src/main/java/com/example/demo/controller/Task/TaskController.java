package com.example.demo.controller.Task;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Category;
import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.TasksRepository;

@Controller
public class TaskController {

    @Autowired
    private TasksRepository taskRepo;
    @Autowired
    private CategoryRepository categoryRepo;

    @GetMapping("/tasks")
    public String index(
            @RequestParam(required = false) Integer categoryId,
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();

        List<Task> tasks = (categoryId != null)
                ? taskRepo.findSortedByCategory(loginUser.getFamilyId(), categoryId)
                : taskRepo.findSorted(loginUser.getFamilyId());

        List<Category> categories = categoryRepo.findAll();
        Map<Integer, String> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));

        model.addAttribute("tasks", tasks);
        model.addAttribute("categories", categories);
        model.addAttribute("categoryMap", categoryMap);
        model.addAttribute("selectedCategory", categoryId);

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
