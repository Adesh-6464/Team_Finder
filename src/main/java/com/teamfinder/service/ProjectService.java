package com.teamfinder.service;

import com.teamfinder.entity.Project;
import com.teamfinder.entity.Project.ProjectStatus;
import com.teamfinder.entity.User;
import com.teamfinder.entity.Skill;
import com.teamfinder.repository.ProjectRepository;
import com.teamfinder.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

@Service
@Transactional
public class ProjectService {
    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private SkillRepository skillRepository;

    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public List<Project> getOpenProjects() {
        return projectRepository.findByStatusOrderByCreatedAtDesc(ProjectStatus.OPEN);
    }

    public List<Project> getUserProjects(User user) {
        return projectRepository.findByCreatedBy(user);
    }

    public List<Project> searchProjects(String query) {
        return projectRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query);
    }

    public Project updateProject(Project project) {
        return projectRepository.save(project);
    }

    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }

    public void addSkillToProject(Long projectId, Long skillId) throws Exception {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new Exception("Project not found"));
        Skill skill = skillRepository.findById(skillId)
            .orElseThrow(() -> new Exception("Skill not found"));
        project.getRequiredSkills().add(skill);
        projectRepository.save(project);
    }

    public void removeSkillFromProject(Long projectId, Long skillId) throws Exception {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new Exception("Project not found"));
        Skill skill = skillRepository.findById(skillId)
            .orElseThrow(() -> new Exception("Skill not found"));
        project.getRequiredSkills().remove(skill);
        projectRepository.save(project);
    }

    public List<Project> getProjectsByStatus(ProjectStatus status) {
        return projectRepository.findByStatus(status);
    }
}
