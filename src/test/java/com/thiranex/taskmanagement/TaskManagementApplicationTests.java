package com.thiranex.taskmanagement;

import com.thiranex.taskmanagement.dto.RegisterRequest;
import com.thiranex.taskmanagement.model.Task;
import com.thiranex.taskmanagement.model.TaskStatus;
import com.thiranex.taskmanagement.model.User;
import com.thiranex.taskmanagement.repository.TaskRepository;
import com.thiranex.taskmanagement.repository.UserRepository;
import com.thiranex.taskmanagement.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class TaskManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void unauthenticatedDashboardRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void registrationCreatesHashedPasswordUser() throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Priya Sharma")
                        .param("username", "priya")
                        .param("email", "priya@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User saved = userRepository.findByUsernameIgnoreCase("priya").orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("secret123");
        assertThat(passwordEncoder.matches("secret123", saved.getPassword())).isTrue();
    }

    @Test
    void fullTaskCrudAndCompletionFlowWorks() throws Exception {
        User alice = createUser("Alice Kumar", "alice", "alice@example.com");

        // Create task
        mockMvc.perform(post("/tasks")
                        .with(user("alice").roles("USER"))
                        .with(csrf())
                        .param("title", "Complete internship task")
                        .param("description", "Finish Spring Boot and Thymeleaf pages")
                        .param("status", "PENDING")
                        .param("priority", "HIGH")
                        .param("dueDate", LocalDate.now().plusDays(2).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        Task created = taskRepository.findByUserOrderByCreatedAtDesc(alice).get(0);
        assertThat(created.getTitle()).isEqualTo("Complete internship task");

        // Dashboard shows task
        mockMvc.perform(get("/dashboard").with(user("alice").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Complete internship task")));

        // View detail page
        mockMvc.perform(get("/tasks/" + created.getId()).with(user("alice").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Finish Spring Boot and Thymeleaf pages")));

        // Edit task
        mockMvc.perform(post("/tasks/" + created.getId())
                        .with(user("alice").roles("USER"))
                        .with(csrf())
                        .param("title", "Updated internship task")
                        .param("description", "Updated description")
                        .param("status", "IN_PROGRESS")
                        .param("priority", "MEDIUM")
                        .param("dueDate", LocalDate.now().plusDays(3).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks/" + created.getId()));

        Task updated = taskRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("Updated internship task");
        assertThat(updated.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);

        // Toggle complete
        mockMvc.perform(post("/tasks/" + created.getId() + "/toggle-complete")
                        .with(user("alice").roles("USER"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        Task completed = taskRepository.findById(created.getId()).orElseThrow();
        assertThat(completed.isCompleted()).isTrue();
        assertThat(completed.getCompletedAt()).isNotNull();

        // Delete task
        mockMvc.perform(post("/tasks/" + created.getId() + "/delete")
                        .with(user("alice").roles("USER"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        assertThat(taskRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void usersCannotAccessOtherUsersTasks() throws Exception {
        User alice = createUser("Alice Kumar", "alice", "alice@example.com");
        createUser("Bob Singh", "bob", "bob@example.com");

        Task aliceTask = new Task();
        aliceTask.setTitle("Alice private task");
        aliceTask.setUser(alice);
        aliceTask = taskRepository.save(aliceTask);

        mockMvc.perform(get("/tasks/" + aliceTask.getId()).with(user("bob").roles("USER")))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/tasks/" + aliceTask.getId() + "/delete")
                        .with(user("bob").roles("USER"))
                        .with(csrf()))
                .andExpect(status().isNotFound());

        assertThat(taskRepository.findById(aliceTask.getId())).isPresent();
    }

    private User createUser(String fullName, String username, String email) {
        RegisterRequest req = new RegisterRequest();
        req.setFullName(fullName);
        req.setUsername(username);
        req.setEmail(email);
        req.setPassword("password123");
        req.setConfirmPassword("password123");
        return userService.register(req);
    }
}
