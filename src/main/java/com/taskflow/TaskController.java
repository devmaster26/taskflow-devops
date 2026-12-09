package com.taskflow;

import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TaskController {

    public record TaskCreate(String title, String description) {}

    public record TaskUpdate(String status) {}

    private static final Set<String> STATUSES = Set.of("todo", "in_progress", "done");
    private final TaskRepository repo;

    @Value("${taskflow.slow.enabled:false}")
    private boolean slowEnabled;

    @Value("${taskflow.slow.delay-ms:3000}")
    private long slowDelayMs;

    public TaskController(TaskRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/tasks")
    public List<Task> list() {
        return repo.findAll();
    }

    @PostMapping("/api/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@RequestBody TaskCreate in) {
        if (in.title() == null || in.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be empty");
        }
        Task t = new Task();
        t.setTitle(in.title());
        t.setDescription(in.description() == null ? "" : in.description());
        return repo.save(t);
    }

    @PatchMapping("/api/tasks/{id}")
    public Task update(@PathVariable String id, @RequestBody TaskUpdate in) {
        Task t = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        if (in.status() == null || !STATUSES.contains(in.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
        t.setStatus(in.status());
        return repo.save(t);
    }

    @GetMapping("/api/demo/slow")
    public String slow() throws InterruptedException {
        if (!slowEnabled) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Thread.sleep(slowDelayMs);
        return "slow response";
    }
}