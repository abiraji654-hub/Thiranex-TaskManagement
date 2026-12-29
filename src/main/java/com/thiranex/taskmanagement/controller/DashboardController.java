package com.thiranex.taskmanagement.controller;

import com.thiranex.taskmanagement.dto.DashboardStats;
import com.thiranex.taskmanagement.dto.TaskForm;
import com.thiranex.taskmanagement.model.Priority;
import com.thiranex.taskmanagement.model.Task;
import com.thiranex.taskmanagement.model.TaskStatus;
import com.thiranex.taskmanagement.model.User;
import com.thiranex.taskmanagement.service.TaskService;
import com.thiranex.taskmanagement.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

/**
 * Displays the authenticated user's responsive task dashboard.
 */
@Controller
public class DashboardController {

    private final UserService userService;
    private final TaskService taskService;

    public DashboardController(UserService userService, TaskService taskService) {
        this.userService = userService;
        this.taskService = taskService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "ALL") String status,
                            @RequestParam(defaultValue = "ALL") String priority,
                            @RequestParam(defaultValue = "dueDate") String sortBy,
                            Authentication authentication,
                            Model model) {

        User currentUser = userService.getByUsername(authentication.getName());
        List<Task> allTasks = taskService.getAllTasks(currentUser);
        List<Task> filteredTasks = taskService.getFilteredTasks(currentUser, keyword, status, priority, sortBy);
        DashboardStats stats = taskService.calculateStats(allTasks);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("tasks", filteredTasks);
        model.addAttribute("stats", stats);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("selectedSort", sortBy);
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("quickTask", new TaskForm());
        model.addAttribute("activePage", "dashboard");

        boolean hasActiveFilters = (keyword != null && !keyword.isBlank())
                || !"ALL".equalsIgnoreCase(status)
                || !"ALL".equalsIgnoreCase(priority);
        model.addAttribute("hasActiveFilters", hasActiveFilters);

        return "dashboard";
    }
}
