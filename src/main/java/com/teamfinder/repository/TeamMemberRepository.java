package com.teamfinder.repository;

import com.teamfinder.entity.TeamMember;
import com.teamfinder.entity.TeamMember.MemberStatus;
import com.teamfinder.entity.Project;
import com.teamfinder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByProject(Project project);
    List<TeamMember> findByUser(User user);
    List<TeamMember> findByProjectAndStatus(Project project, MemberStatus status);
    Optional<TeamMember> findByProjectAndUser(Project project, User user);
    Integer countByProjectAndStatus(Project project, MemberStatus status);
}
