
package com.smarthire.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import com.smarthire.entity.Recruiter;
@Repository
public interface RecruiterRepository
        extends JpaRepository<Recruiter, Long> {
	Optional<Recruiter> findByUserId(Long userId);
}
