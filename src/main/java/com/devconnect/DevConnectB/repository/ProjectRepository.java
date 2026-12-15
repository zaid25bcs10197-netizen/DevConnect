package com.devconnect.DevConnectB.repository;

import com.devconnect.DevConnectB.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findDistinctByOwner_Id(Long developerId);
    @Query("select distinct p from Project p join p.requiredSkills s where lower(s) = lower(:skill)")
    List<Project> findByRequiredSkill(@Param("skill") String skill);
}
