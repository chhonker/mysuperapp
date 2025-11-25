package io.sumit.mysuperapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "fincrime_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FincrimeDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String transactionId;

    @Column(nullable = false)
    private Double transactionAmount;

    @Column(nullable = false)
    private String transactionCurrency;

    @Column(nullable = false)
    private Instant transactionDate;

    private String transactionDateStr;
    private String transactionType;
    private Double suspicionScore;
    private Boolean alertGenerated;

    @Column(columnDefinition = "TEXT")
    private String watchlistHits; // Stored as JSON string

    private String location;
    private String channel;

    @OneToOne(mappedBy = "fincrimeData", cascade = CascadeType.ALL, orphanRemoval = true)
    private DataEntity data;
}

