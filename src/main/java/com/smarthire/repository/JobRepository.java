	package com.smarthire.repository;
	import java.util.List;
	
	
	import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
	
	import com.smarthire.entity.Job;
import com.smarthire.entity.JobStatus;
	@Repository
	public interface JobRepository extends JpaRepository<Job, Long>,JpaSpecificationExecutor<Job> {
		
		// Search jobs by title (partial and case-insensitive)
	    List<Job> findByTitleContainingIgnoreCase(String title);

	    // Search jobs by location (partial and case-insensitive)
	    List<Job> findByLocationContainingIgnoreCase(String location); 
	    
	    long countByRecruiter_User_Id(Long userId);

	    @Query(value = "SELECT COUNT(*) FROM jobs j " +
	            "JOIN recruiters r ON j.recruiter_id = r.id " +
	            "WHERE r.user_id = :userId " +
	            "AND j.status = :status",
	            nativeQuery = true)
	    long countRecruiterJobsByStatus(
	            @Param("userId") Long userId,
	            @Param("status") String status);
	}
