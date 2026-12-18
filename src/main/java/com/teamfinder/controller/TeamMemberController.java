package com.teamfinder.controller;

import com.teamfinder.entity.Project;
import com.teamfinder.entity.TeamMember;
import com.teamfinder.entity.User;
import com.teamfinder.service.ProjectService;
import com.teamfinder.service.TeamMemberService;
import com.teamfinder.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/team")
public class TeamMemberController {
    @Autowired
    private TeamMemberService teamMemberService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @PostMapping("/apply/{projectId}")
    public String applyToProject(@PathVariable Long projectId,
                                @RequestParam(required = false) String role,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<Project> projectOpt = projectService.getProjectById(projectId);
        if (projectOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Project not found");
            return "redirect:/projects";
        }

        try {
            Optional<User> userOpt = userService.getUserById(user.getId());
            if (userOpt.isPresent()) {
                teamMemberService.applyToProject(projectOpt.get(), userOpt.get(), role != null ? role : "Team Member");
                redirectAttributes.addFlashAttribute("success", "Application submitted");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    @GetMapping("/applications/{projectId}")
    public String viewApplications(@PathVariable Long projectId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<Project> projectOpt = projectService.getProjectById(projectId);
        if (projectOpt.isEmpty() || !projectOpt.get().getCreatedBy().getId().equals(user.getId())) {
            return "redirect:/projects";
        }

        List<TeamMember> applications = teamMemberService.getPendingApplications(projectOpt.get());
        model.addAttribute("project", projectOpt.get());
        model.addAttribute("applications", applications);
        model.addAttribute("user", user);
        return "team/applications";
    }

    @PostMapping("/accept/{memberId}")
    public String acceptMember(@PathVariable Long memberId, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            Optional<TeamMember> memberOpt = Optional.of(null);
            teamMemberService.acceptMember(memberId);
            redirectAttributes.addFlashAttribute("success", "Member accepted");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/reject/{memberId}")
    public String rejectMember(@PathVariable Long memberId, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            teamMemberService.rejectMember(memberId);
            redirectAttributes.addFlashAttribute("success", "Application rejected");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/remove/{memberId}")
    public String removeMember(@PathVariable Long memberId, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            teamMemberService.removeMember(memberId);
            redirectAttributes.addFlashAttribute("success", "Member removed");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/my-applications")
    public String myApplications(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<User> userOpt = userService.getUserById(user.getId());
        if (userOpt.isPresent()) {
            List<TeamMember> applications = teamMemberService.getUserApplications(userOpt.get());
            model.addAttribute("applications", applications);
        }
        model.addAttribute("user", user);
        return "team/my-applications";
    }
}
