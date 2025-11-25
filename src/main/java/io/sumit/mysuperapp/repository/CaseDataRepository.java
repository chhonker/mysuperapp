package io.sumit.mysuperapp.repository;

import io.sumit.mysuperapp.entity.CaseDataEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CaseDataRepository extends JpaRepository<CaseDataEntity, Long> {

    Optional<CaseDataEntity> findByCaseId(String caseId);

    Page<CaseDataEntity> findAll(Pageable pageable);

    Page<CaseDataEntity> findByCaseStatus(String caseStatus, Pageable pageable);

    Page<CaseDataEntity> findByCaseType(String caseType, Pageable pageable);

    Page<CaseDataEntity> findByPriorityLevel(String priorityLevel, Pageable pageable);
}

