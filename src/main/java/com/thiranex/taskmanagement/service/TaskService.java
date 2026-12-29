package com.thiranex.taskmanagement.service;

import com.thiranex.taskmanagement.dto.DashboardStats;
import com.thiranex.taskmanagement.dto.TaskForm;
import com.thiranex.taskmanagement.exception.ResourceNotFoundException;
import com.thiranex.taskmanagement.model.Priority;
import com.thiranex.taskmanagement.model.Task;
import com.thiranex.taskmanagement.model.TaskStatus;
import com.thiranex.taskmanagement.model.User;
import com.thiranex.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Business logic for creating, viewing, filtering, updating, completing,
 * and deleting user-scoped tasks.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks(User user) {
        return taskRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Task> getFilteredTasks(User user, String keyword, String status, String priority, String sortBy) {
        List<Task> tasks = taskRepository.findByUserOrderByCreatedAtDesc(user);

        String search = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        TaskStatus statusFilter = parseStatus(status);
        Priority priorityFilter = parsePriority(priority);
        String sortKey = sortBy == null ? "dueDate" : sortBy.trim();

        Comparator<Task> comparator = switch (sortKey) {
            case "newest" -> Comparator.comparing(Task::getCreatedAt).reversed();
            case "priority" -> Comparator
                    .comparing((Task t) -> t.isCompleted() ? 1 : 0)
                    .thenComparing((Task t) -> t.getPriority().getRank(), Comparator.reverseOrder())
                    .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "title" -> Comparator
                    .comparing((Task t) -> t.getTitle().toLowerCase(Locale.ROOT));
            default -> Comparator
                    .comparing((Task t) -> t.isCompleted() ? 1 : 0)
                    .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing((Task t) -> t.getPriority().getRank(), Comparator.reverseOrder())
                    .thenComparing(Task::getCreatedAt, Comparator.reverseOrder());
        };

        return tasks.stream()
                .filter(task -> search.isEmpty()
                        || task.getTitle().toLowerCase(Locale.ROOT).contains(search)
                        || (task.getDescription() != null && task.getDescription().toLowerCase(Locale.ROOT).contains(search)))
                .filter(task -> statusFilter == null || task.getStatus() == statusFilter)
                .filter(task -> priorityFilter == null || task.getPriority() == priorityFilter)
                .sorted(comparator)
                .toList();
    }

    @Transactional(readOnly = true)
    public DashboardStats calculateStats(List<Task> allTasks) {
        long total = allTasks.size();
        long completed = allTasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long pending = allTasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
        long inProgress = allTasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long highPriorityActive = allTasks.stream()
                .filter(t -> !t.isCompleted() && t.getPriority() == Priority.HIGH)
                .count();
        LocalDate today = LocalDate.now();
        long overdue = allTasks.stream()
                .filter(t -> !t.isCompleted() && t.getDueDate() != null && t.getDueDate().isBefore(today))
                .count();
        int completionPercent = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);

        return new DashboardStats(total, completed, pending, inProgress, highPriorityActive, overdue, completionPercent);
    }

    @Transactional(readOnly = true)
    public Task getTaskForUser(Long taskId, User user) {
        return taskRepository.findByIdAndUser(taskId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found or you do not have permission to access it."));
    }

    @Transactional
    public Task createTask(TaskForm form, User user) {
        Task task = new Task();
        applyFormToTask(form, task);
        task.setUser(user);
        return taskRepository.save(task);
    }

    @Transactional
    public Task updateTask(Long taskId, TaskForm form, User user) {
        Task task = getTaskForUser(taskId, user);
        applyFormToTask(form, task);
        return taskRepository.save(task);
    }

    @Transactional
    public Task toggleComplete(Long taskId, User user) {
        Task task = getTaskForUser(taskId, user);
        if (task.isCompleted()) {
            task.setStatus(TaskStatus.PENDING);
        } else {
            task.setStatus(TaskStatus.COMPLETED);
        }
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long taskId, User user) {
        Task task = getTaskForUser(taskId, user);
        taskRepository.delete(task);
    }

    private void applyFormToTask(TaskForm form, Task task) {
        task.setTitle(form.getTitle().trim());
        String desc = form.getDescription();
        task.setDescription((desc == null || desc.isBlank()) ? null : desc.trim());
        task.setStatus(form.getStatus() == null ? TaskStatus.PENDING : form.getStatus());
        task.setPriority(form.getPriority() == null ? Priority.MEDIUM : form.getPriority());
        task.setDueDate(form.getDueDate());
    }

    private TaskStatus parseStatus(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return TaskStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private Priority parsePriority(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return Priority.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
