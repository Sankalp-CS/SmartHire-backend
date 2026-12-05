
package com.smarthire.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smarthire.entity.Candidate;
@Repository
public interface CandidateRepository
        extends JpaRepository<Candidate, Long> {
	Optional<Candidate> findByUserId(Long userId);
}
