package com.teamfinder.repository;

import com.teamfinder.entity.Project;
import com.teamfinder.entity.Project.ProjectStatus;
import com.teamfinder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByStatus(ProjectStatus status);
    List<Project> findByCreatedBy(User user);
    List<Project> findByStatusOrderByCreatedAtDesc(ProjectStatus status);
    List<Project> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
}
