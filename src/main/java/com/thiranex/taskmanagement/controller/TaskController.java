package com.thiranex.taskmanagement.controller;

import com.thiranex.taskmanagement.dto.TaskForm;
import com.thiranex.taskmanagement.model.Priority;
import com.thiranex.taskmanagement.model.Task;
import com.thiranex.taskmanagement.model.TaskStatus;
import com.thiranex.taskmanagement.model.User;
import com.thiranex.taskmanagement.service.TaskService;
import com.thiranex.taskmanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles task CRUD operations and completion toggling.
 */
@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    public TaskController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    @GetMapping("/new")
    public String showCreateForm(Authentication authentication, Model model) {
        User currentUser = userService.getByUsername(authentication.getName());
        prepareFormModel(model, currentUser, new TaskForm(), false);
        return "tasks/form";
    }

    @PostMapping
    public String createTask(@Valid @ModelAttribute("taskForm") TaskForm taskForm,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByUsername(authentication.getName());
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, currentUser, taskForm, false);
            return "tasks/form";
        }

        Task created = taskService.createTask(taskForm, currentUser);
        redirectAttributes.addFlashAttribute("successMessage",
                "Task \"" + created.getTitle() + "\" created successfully.");
        return "redirect:/dashboard";
    }

    @GetMapping("/{id}")
    public String viewTask(@PathVariable Long id,
                           Authentication authentication,
                           Model model) {
        User currentUser = userService.getByUsername(authentication.getName());
        Task task = taskService.getTaskForUser(id, currentUser);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("task", task);
        model.addAttribute("activePage", "dashboard");
        return "tasks/view";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id,
                               Authentication authentication,
                               Model model) {
        User currentUser = userService.getByUsername(authentication.getName());
        Task task = taskService.getTaskForUser(id, currentUser);
        prepareFormModel(model, currentUser, TaskForm.fromTask(task), true);
        return "tasks/form";
    }

    @PostMapping("/{id}")
    public String updateTask(@PathVariable Long id,
                             @Valid @ModelAttribute("taskForm") TaskForm taskForm,
                             BindingResult bindingResult,
                             Authentication authentication,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByUsername(authentication.getName());
        taskForm.setId(id);
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, currentUser, taskForm, true);
            return "tasks/form";
        }

        Task updated = taskService.updateTask(id, taskForm, currentUser);
        redirectAttributes.addFlashAttribute("successMessage",
                "Task \"" + updated.getTitle() + "\" updated successfully.");
        return "redirect:/tasks/" + updated.getId();
    }

    @PostMapping("/{id}/toggle-complete")
    public String toggleComplete(@PathVariable Long id,
                                 @RequestParam(defaultValue = "dashboard") String returnTo,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByUsername(authentication.getName());
        Task updated = taskService.toggleComplete(id, currentUser);

        String message = updated.isCompleted()
                ? "Marked \"" + updated.getTitle() + "\" as completed!"
                : "Moved \"" + updated.getTitle() + "\" back to pending.";
        redirectAttributes.addFlashAttribute("successMessage", message);

        if ("view".equalsIgnoreCase(returnTo)) {
            return "redirect:/tasks/" + id;
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByUsername(authentication.getName());
        Task task = taskService.getTaskForUser(id, currentUser);
        String deletedTitle = task.getTitle();
        taskService.deleteTask(id, currentUser);

        redirectAttributes.addFlashAttribute("successMessage",
                "Task \"" + deletedTitle + "\" was deleted.");
        return "redirect:/dashboard";
    }

    private void prepareFormModel(Model model, User currentUser, TaskForm taskForm, boolean isEdit) {
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("taskForm", taskForm);
        model.addAttribute("isEdit", isEdit);
        model.addAttribute("statuses", TaskStatus.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("activePage", isEdit ? "dashboard" : "new-task");
    }
}
