package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByEmployer(User employer);
    List<Job> findByCompanyId(Long companyId);
    List<Job> findByActiveTrue();
    List<Job> findByCategoryAndActiveTrue(String category);

    @Query("SELECT j FROM Job j WHERE j.active = true AND LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<Job> findByLocation(@Param("location") String location);

    @Query("SELECT j FROM Job j WHERE j.active = true AND LOWER(j.skills) LIKE LOWER(CONCAT('%', :skills, '%'))")
    List<Job> findBySkills(@Param("skills") String skills);

    @Query("SELECT j FROM Job j WHERE j.active = true AND " +
           "(LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.skills) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(j.location) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Job> searchJobs(@Param("keyword") String keyword);

    @Query("SELECT j FROM Job j WHERE j.active = true AND " +
           "(:location IS NULL OR :location = '' OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:skills IS NULL OR :skills = '' OR LOWER(j.skills) LIKE LOWER(CONCAT('%', :skills, '%')))")
    List<Job> findByLocationAndSkills(@Param("location") String location, @Param("skills") String skills);
}
