// ProjectRepository.java
package com.deepak.taskManager.repository;

import com.deepak.taskManager.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> { }