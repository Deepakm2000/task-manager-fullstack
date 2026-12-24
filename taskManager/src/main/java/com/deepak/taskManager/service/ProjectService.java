// ProjectService.java
package com.deepak.taskManager.service;

import com.deepak.taskManager.dto.ProjectRequest;
import com.deepak.taskManager.dto.ProjectResponse;
import com.deepak.taskManager.entity.Project;
import com.deepak.taskManager.exception.ResourceNotFoundException;
import com.deepak.taskManager.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor               // constructor injection for the final fields
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;

    @Transactional
    public ProjectResponse create(ProjectRequest req) {
        Project p = new Project();
        p.setName(req.name());
        p.setDescription(req.description());
        return ProjectResponse.from(projectRepository.save(p));
    }

    public List<ProjectResponse> getAll() {
        return projectRepository.findAll().stream().map(ProjectResponse::from).toList();
    }

    public ProjectResponse getById(Long id) {
        return projectRepository.findById(id).map(ProjectResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }
}