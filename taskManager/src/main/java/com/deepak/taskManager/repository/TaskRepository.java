// TaskRepository.java
package com.deepak.taskManager.repository;

import com.deepak.taskManager.entity.Task;
import com.deepak.taskManager.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // Derived queries: Spring builds the SQL from the method name.
    // @EntityGraph loads the assignee in the SAME query -> avoids the N+1 problem
    @EntityGraph(attributePaths = "assignee")
    Page<Task> findByProjectId(Long projectId, Pageable pageable);

    @EntityGraph(attributePaths = "assignee")
    Page<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status, Pageable pageable);
}