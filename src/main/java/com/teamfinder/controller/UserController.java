package com.teamfinder.controller;

import com.teamfinder.entity.User;
import com.teamfinder.entity.Skill;
import com.teamfinder.service.UserService;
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
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private SkillService skillService;

    @GetMapping
    public String listUsers(Model model, HttpSession session) {
        List<User> users = userService.getAllActiveUsers();
        List<Skill> skills = skillService.getAllSkills();
        model.addAttribute("users", users);
        model.addAttribute("skills", skills);
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "users/list";
    }

    @GetMapping("/search")
    public String searchUsers(@RequestParam String query, Model model, HttpSession session) {
        List<User> users = userService.searchUsers(query);
        model.addAttribute("users", users);
        model.addAttribute("query", query);
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "users/list";
    }

    @GetMapping("/{id}")
    public String viewProfile(@PathVariable Long id, Model model, HttpSession session) {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return "redirect:/users";
        }
        model.addAttribute("profile", userOpt.get());
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "users/profile";
    }

    @GetMapping("/profile/edit")
    public String showEditProfileForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Optional<User> userOpt = userService.getUserById(user.getId());
        List<Skill> skills = skillService.getAllSkills();
        model.addAttribute("user", userOpt.get());
        model.addAttribute("skills", skills);
        return "users/edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String firstName,
                               @RequestParam String lastName,
                               @RequestParam String bio,
                               @RequestParam String availability,
                               @RequestParam(required = false) List<Long> skillIds,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            Optional<User> userOpt = userService.getUserById(user.getId());
            if (userOpt.isEmpty()) {
                return "redirect:/auth/login";
            }

            User updatedUser = userOpt.get();
            updatedUser.setFirstName(firstName);
            updatedUser.setLastName(lastName);
            updatedUser.setBio(bio);
            updatedUser.setAvailability(availability);

            if (skillIds != null) {
                Set<Skill> skills = new HashSet<>();
                for (Long skillId : skillIds) {
                    skillService.getSkillById(skillId).ifPresent(skills::add);
                }
                updatedUser.setSkills(skills);
            }

            userService.updateUser(updatedUser);
            session.setAttribute("user", updatedUser);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully");
            return "redirect:/users/" + user.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating profile");
            return "redirect:/users/profile/edit";
        }
    }

    @GetMapping("/skill-match/{projectId}")
    public String getSkillMatches(@PathVariable Long projectId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "users/skill-match";
    }
}
