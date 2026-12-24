// TaskService.java
package com.deepak.taskManager.service;

import com.deepak.taskManager.dto.PageResponse;
import com.deepak.taskManager.dto.TaskRequest;
import com.deepak.taskManager.dto.TaskResponse;
import com.deepak.taskManager.entity.*;
import com.deepak.taskManager.exception.ResourceNotFoundException;
import com.deepak.taskManager.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional
    public TaskResponse create(Long projectId, TaskRequest req) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        Task task = new Task();
        task.setTitle(req.title());
        task.setDescription(req.description());
        task.setDueDate(req.dueDate());
        if (req.status() != null) task.setStatus(req.status());
        task.setProject(project);
        if (req.assigneeId() != null) task.setAssignee(findUser(req.assigneeId()));
        return TaskResponse.from(taskRepository.save(task));
    }

    public PageResponse<TaskResponse> list(Long projectId, TaskStatus status, Pageable pageable) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        Page<Task> page = (status == null)
                ? taskRepository.findByProjectId(projectId, pageable)
                : taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
        return PageResponse.from(page.map(TaskResponse::from));
    }

    public TaskResponse getById(Long id) {
        return TaskResponse.from(findTask(id));
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus status) {
        Task task = findTask(id);
        task.setStatus(status);        // no save() needed: dirty checking writes the change on commit
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long id) {
        taskRepository.delete(findTask(id));
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}