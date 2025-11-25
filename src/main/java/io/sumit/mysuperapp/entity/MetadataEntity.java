package io.sumit.mysuperapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetadataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String metadataId; // From Avro metadata.id

    @Column(nullable = false)
    private Instant createdAt;

    private String createdAtStr;
    private String correlationId;
    private String source;
    private String eventType;
    private String eventCategory;
    private String schemaVersion;
    private String producer;
    private String traceId;
    private String priority;

    @OneToOne(mappedBy = "metadata", cascade = CascadeType.ALL, orphanRemoval = true)
    private EventEntity event;
}

