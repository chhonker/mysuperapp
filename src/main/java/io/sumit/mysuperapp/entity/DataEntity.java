package io.sumit.mysuperapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "customer_profile_id", nullable = false)
    private CustomerProfileEntity customerProfile;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "fincrime_data_id", nullable = false)
    private FincrimeDataEntity fincrimeData;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "case_data_id", nullable = false)
    private CaseDataEntity caseData;

    @OneToOne(mappedBy = "data", cascade = CascadeType.ALL, orphanRemoval = true)
    private EventEntity event;
}

