package com.teamfinder.controller;

import com.teamfinder.entity.Project;
import com.teamfinder.entity.Skill;
import com.teamfinder.entity.User;
import com.teamfinder.service.ProjectService;
import com.teamfinder.service.SkillService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/projects")
public class ProjectController {
    @Autowired
    private ProjectService projectService;

    @Autowired
    private SkillService skillService;

    @GetMapping
    public String listProjects(Model model, HttpSession session) {
        List<Project> projects = projectService.getOpenProjects();
        model.addAttribute("projects", projects);
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "projects/list";
    }

    @GetMapping("/search")
    public String searchProjects(@RequestParam String query, Model model, HttpSession session) {
        List<Project> projects = projectService.searchProjects(query);
        model.addAttribute("projects", projects);
        model.addAttribute("query", query);
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "projects/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }
        List<Skill> skills = skillService.getAllSkills();
        model.addAttribute("skills", skills);
        model.addAttribute("project", new Project());
        return "projects/create";
    }

    @PostMapping("/create")
    public String createProject(@RequestParam String title,
                              @RequestParam String description,
                              @RequestParam String details,
                              @RequestParam Integer requiredMembers,
                              @RequestParam String startDate,
                              @RequestParam String deadline,
                              @RequestParam(required = false) List<Long> skillIds,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            Project project = new Project();
            project.setTitle(title);
            project.setDescription(description);
            project.setDetails(details);
            project.setRequiredMembers(requiredMembers);
            project.setStartDate(java.time.LocalDateTime.parse(startDate.replace("T", " ").substring(0, 19)));
            project.setDeadline(java.time.LocalDateTime.parse(deadline.replace("T", " ").substring(0, 19)));
            project.setCreatedBy(user);

            if (skillIds != null) {
                Set<Skill> skills = new HashSet<>();
                for (Long skillId : skillIds) {
                    skillService.getSkillById(skillId).ifPresent(skills::add);
                }
                project.setRequiredSkills(skills);
            }

            projectService.createProject(project);
            redirectAttributes.addFlashAttribute("success", "Project created successfully");
            return "redirect:/projects";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating project: " + e.getMessage());
            return "redirect:/projects/create";
        }
    }

    @GetMapping("/{id}")
    public String viewProject(@PathVariable Long id, Model model, HttpSession session) {
        Optional<Project> projectOpt = projectService.getProjectById(id);
        if (projectOpt.isEmpty()) {
            return "redirect:/projects";
        }
        model.addAttribute("project", projectOpt.get());
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "projects/view";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<Project> projectOpt = projectService.getProjectById(id);
        if (projectOpt.isEmpty() || !projectOpt.get().getCreatedBy().getId().equals(user.getId())) {
            return "redirect:/projects";
        }

        List<Skill> skills = skillService.getAllSkills();
        model.addAttribute("project", projectOpt.get());
        model.addAttribute("skills", skills);
        return "projects/edit";
    }

    @PostMapping("/{id}/update")
    public String updateProject(@PathVariable Long id,
                               @RequestParam String title,
                               @RequestParam String description,
                               @RequestParam String details,
                               @RequestParam Integer requiredMembers,
                               @RequestParam(required = false) List<Long> skillIds,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<Project> projectOpt = projectService.getProjectById(id);
        if (projectOpt.isEmpty() || !projectOpt.get().getCreatedBy().getId().equals(user.getId())) {
            return "redirect:/projects";
        }

        try {
            Project project = projectOpt.get();
            project.setTitle(title);
            project.setDescription(description);
            project.setDetails(details);
            project.setRequiredMembers(requiredMembers);

            if (skillIds != null) {
                Set<Skill> skills = new HashSet<>();
                for (Long skillId : skillIds) {
                    skillService.getSkillById(skillId).ifPresent(skills::add);
                }
                project.setRequiredSkills(skills);
            }

            projectService.updateProject(project);
            redirectAttributes.addFlashAttribute("success", "Project updated successfully");
            return "redirect:/projects/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating project");
            return "redirect:/projects/" + id + "/edit";
        }
    }

    @GetMapping("/{id}/delete")
    public String deleteProject(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<Project> projectOpt = projectService.getProjectById(id);
        if (projectOpt.isEmpty() || !projectOpt.get().getCreatedBy().getId().equals(user.getId())) {
            return "redirect:/projects";
        }

        projectService.deleteProject(id);
        redirectAttributes.addFlashAttribute("success", "Project deleted successfully");
        return "redirect:/projects";
    }
}
