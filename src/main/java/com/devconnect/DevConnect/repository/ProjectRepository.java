package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByProjectOwner_Id(Long developerId);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.techStack t LEFT JOIN p.skills skillLabel WHERE LOWER(t.name) = LOWER(:skill) OR LOWER(skillLabel) = LOWER(:skill)")
    List<Project> findBySkillName(@Param("skill") String skill);
}
