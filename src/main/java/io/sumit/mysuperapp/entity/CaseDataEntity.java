package io.sumit.mysuperapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "case_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CaseDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String caseId;

    @Column(nullable = false)
    private String caseStatus;

    @Column(nullable = false)
    private String caseType;

    private String assignedTo;
    private Instant openedAt;
    private String openedAtStr;
    private Instant lastUpdated;
    private String lastUpdatedStr;
    private String resolution;
    private String priorityLevel;

    @Column(columnDefinition = "TEXT")
    private String relatedTransactions; // Stored as JSON string

    @Column(columnDefinition = "TEXT")
    private String comments; // Stored as JSON string

    @OneToOne(mappedBy = "caseData", cascade = CascadeType.ALL, orphanRemoval = true)
    private DataEntity data;
}

