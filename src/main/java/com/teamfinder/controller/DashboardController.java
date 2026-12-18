package com.teamfinder.controller;

import com.teamfinder.entity.User;
import com.teamfinder.service.ProjectService;
import com.teamfinder.service.UserService;
import com.teamfinder.service.TeamMemberService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Optional;

@Controller
public class DashboardController {
    @Autowired
    private ProjectService projectService;

    @Autowired
    private UserService userService;

    @Autowired
    private TeamMemberService teamMemberService;

    @GetMapping("/")
    public String index(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        if (user != null) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<User> userOpt = userService.getUserById(user.getId());
        if (userOpt.isPresent()) {
            User currentUser = userOpt.get();
            model.addAttribute("userProjects", projectService.getUserProjects(currentUser));
            model.addAttribute("openProjects", projectService.getOpenProjects());
            model.addAttribute("user", currentUser);
            return "dashboard";
        }
        return "redirect:/auth/login";
    }
}
