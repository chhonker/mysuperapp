package io.sumit.mysuperapp.api;

import io.sumit.mysuperapp.entity.*;
import io.sumit.mysuperapp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/events/query")
@RequiredArgsConstructor
public class EventQueryController {

    private final EventRepository eventRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final FincrimeDataRepository fincrimeDataRepository;
    private final CaseDataRepository caseDataRepository;

    @GetMapping
    public ResponseEntity<Page<EventEntity>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EventEntity> events = eventRepository.findAll(pageable);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventEntity> getEventById(@PathVariable Long id) {
        return eventRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/event-id/{eventId}")
    public ResponseEntity<EventEntity> getEventByEventId(@PathVariable String eventId) {
        return eventRepository.findByEventId(eventId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<EventEntity>> filterEvents(
            @RequestParam(required = false) String changeCategory,
            @RequestParam(required = false) String changeType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<EventEntity> events;

        if (changeCategory != null) {
            events = eventRepository.findByChangeCategory(changeCategory, pageable);
        } else if (changeType != null) {
            events = eventRepository.findByChangeType(changeType, pageable);
        } else if (startDate != null && endDate != null) {
            events = eventRepository.findByCreatedAtBetween(startDate, endDate, pageable);
        } else if (minAmount != null) {
            events = eventRepository.findByTransactionAmountGreaterThanEqual(minAmount, pageable);
        } else {
            events = eventRepository.findAll(pageable);
        }

        return ResponseEntity.ok(events);
    }

    @GetMapping("/customer-profiles")
    public ResponseEntity<Page<CustomerProfileEntity>> getAllCustomerProfiles(
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String kycStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CustomerProfileEntity> profiles;

        if (riskLevel != null) {
            profiles = customerProfileRepository.findByRiskLevel(riskLevel, pageable);
        } else if (kycStatus != null) {
            profiles = customerProfileRepository.findByKycStatus(kycStatus, pageable);
        } else {
            profiles = customerProfileRepository.findAll(pageable);
        }

        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/customer-profiles/{customerId}")
    public ResponseEntity<CustomerProfileEntity> getCustomerProfileByCustomerId(@PathVariable String customerId) {
        return customerProfileRepository.findByCustomerId(customerId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/fincrime-data")
    public ResponseEntity<Page<FincrimeDataEntity>> getAllFincrimeData(
            @RequestParam(required = false) String transactionType,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<FincrimeDataEntity> fincrimeData;

        if (transactionType != null) {
            fincrimeData = fincrimeDataRepository.findByTransactionType(transactionType, pageable);
        } else if (minAmount != null) {
            fincrimeData = fincrimeDataRepository.findByTransactionAmountGreaterThanEqual(minAmount, pageable);
        } else {
            fincrimeData = fincrimeDataRepository.findAll(pageable);
        }

        return ResponseEntity.ok(fincrimeData);
    }

    @GetMapping("/fincrime-data/{transactionId}")
    public ResponseEntity<FincrimeDataEntity> getFincrimeDataByTransactionId(@PathVariable String transactionId) {
        return fincrimeDataRepository.findByTransactionId(transactionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/case-data")
    public ResponseEntity<Page<CaseDataEntity>> getAllCaseData(
            @RequestParam(required = false) String caseStatus,
            @RequestParam(required = false) String caseType,
            @RequestParam(required = false) String priorityLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CaseDataEntity> caseData;

        if (caseStatus != null) {
            caseData = caseDataRepository.findByCaseStatus(caseStatus, pageable);
        } else if (caseType != null) {
            caseData = caseDataRepository.findByCaseType(caseType, pageable);
        } else if (priorityLevel != null) {
            caseData = caseDataRepository.findByPriorityLevel(priorityLevel, pageable);
        } else {
            caseData = caseDataRepository.findAll(pageable);
        }

        return ResponseEntity.ok(caseData);
    }

    @GetMapping("/case-data/{caseId}")
    public ResponseEntity<CaseDataEntity> getCaseDataByCaseId(@PathVariable String caseId) {
        return caseDataRepository.findByCaseId(caseId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}

