
package com.smarthire.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smarthire.entity.SavedJob;

@Repository
public interface SavedJobRepository
        extends JpaRepository<SavedJob, Long> {

    boolean existsByCandidate_IdAndJob_Id(
            Long candidateId,
            Long jobId);

    List<SavedJob> findAllByCandidate_IdOrderBySavedAtDesc(
            Long candidateId);
}
