
package com.smarthire.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatus;
@Repository

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {
	List<Application> findByCandidateId(Long candidate_Id);
	List<Application> findByJobId(Long job_Id);
	boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);
	List<Application> findByJob_Recruiter_User_Id(Long userId);
	long countByJob_Recruiter_User_Id(Long userId);

	long countByJob_Recruiter_User_IdAndStatus(
	        Long userId, ApplicationStatus status);
	
	long countByCandidate_User_Id(Long userId);

	long countByCandidate_User_IdAndStatus(
	        Long userId, ApplicationStatus status);
}
