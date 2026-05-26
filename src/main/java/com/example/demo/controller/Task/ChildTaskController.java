package com.example.demo.controller.Task;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.entity.Task;
import com.example.demo.entity.User;
import com.example.demo.model.CustomUserDetails;
import com.example.demo.repository.TasksRepository;

@Controller
@PreAuthorize("hasRole('CHILD')")
public class ChildTaskController {

    @Autowired
    private TasksRepository taskRepo;

    @GetMapping("/main")
    public String main(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {

        User loginUser = userDetails.getUser();

        List<Task> tasks = taskRepo.findByAssignedToAndStatusIn(
                loginUser.getId(),
                List.of("pending", "rejected")
        );

        model.addAttribute("tasks", tasks);
        return "main";
    }

    @PostMapping("/tasks/done/{id}")
    @PreAuthorize("hasRole('CHILD')")
    public String completeTask(@PathVariable Integer id) {

        Task task = taskRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("タスクが見つかりませんでした"));

        task.setStatus("done");
        taskRepo.save(task);

        return "redirect:/main";
    }
}
