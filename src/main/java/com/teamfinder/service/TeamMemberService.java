package com.teamfinder.service;

import com.teamfinder.entity.TeamMember;
import com.teamfinder.entity.TeamMember.MemberStatus;
import com.teamfinder.entity.Project;
import com.teamfinder.entity.User;
import com.teamfinder.repository.TeamMemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TeamMemberService {
    @Autowired
    private TeamMemberRepository teamMemberRepository;

    public TeamMember applyToProject(Project project, User user, String role) throws Exception {
        Optional<TeamMember> existing = teamMemberRepository.findByProjectAndUser(project, user);
        if (existing.isPresent()) {
            throw new Exception("User already applied to this project");
        }

        TeamMember member = new TeamMember();
        member.setProject(project);
        member.setUser(user);
        member.setRole(role);
        member.setStatus(MemberStatus.PENDING);
        return teamMemberRepository.save(member);
    }

    public TeamMember acceptMember(Long memberId) throws Exception {
        TeamMember member = teamMemberRepository.findById(memberId)
            .orElseThrow(() -> new Exception("Team member not found"));
        member.setStatus(MemberStatus.ACCEPTED);
        return teamMemberRepository.save(member);
    }

    public TeamMember rejectMember(Long memberId) throws Exception {
        TeamMember member = teamMemberRepository.findById(memberId)
            .orElseThrow(() -> new Exception("Team member not found"));
        member.setStatus(MemberStatus.REJECTED);
        return teamMemberRepository.save(member);
    }

    public void removeMember(Long memberId) throws Exception {
        TeamMember member = teamMemberRepository.findById(memberId)
            .orElseThrow(() -> new Exception("Team member not found"));
        member.setStatus(MemberStatus.REMOVED);
        teamMemberRepository.save(member);
    }

    public List<TeamMember> getProjectTeam(Project project) {
        return teamMemberRepository.findByProject(project);
    }

    public List<TeamMember> getUserApplications(User user) {
        return teamMemberRepository.findByUser(user);
    }

    public List<TeamMember> getPendingApplications(Project project) {
        return teamMemberRepository.findByProjectAndStatus(project, MemberStatus.PENDING);
    }

    public List<TeamMember> getAcceptedMembers(Project project) {
        return teamMemberRepository.findByProjectAndStatus(project, MemberStatus.ACCEPTED);
    }

    public Optional<TeamMember> getApplication(Project project, User user) {
        return teamMemberRepository.findByProjectAndUser(project, user);
    }

    public Integer getAcceptedMemberCount(Project project) {
        return teamMemberRepository.countByProjectAndStatus(project, MemberStatus.ACCEPTED);
    }

    public void deleteMember(Long memberId) {
        teamMemberRepository.deleteById(memberId);
    }
}
