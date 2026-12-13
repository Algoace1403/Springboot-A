package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Projects whose tech stack contains the skill (case insensitive).
     * A plain JOIN is used, not JOIN FETCH: fetching here would load only the
     * matching skill and the response would be missing the rest of the tech stack.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkill(@Param("skillName") String skillName);

    /**
     * Projects the developer owns or is a member of.
     * LEFT JOIN keeps projects without members, DISTINCT removes the duplicate
     * rows produced when a project has several members.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);

    // Does this owner already have a project with this title?
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    // Same check for updates, ignoring the project that is being updated
    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);
}
