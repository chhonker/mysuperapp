package io.sumit.mysuperapp.service;

import io.sumit.mysuperapp.util.ErrorClassifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class RetryService {

    private final ErrorClassifier errorClassifier;

    @Retryable(
            value = {Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2),
            exceptionExpression = "@errorClassifier.classify(#root) == T(io.sumit.mysuperapp.util.ErrorClassifier.ErrorType).RETRIABLE"
    )
    public <T> T executeWithRetry(Supplier<T> supplier) {
        return supplier.get();
    }

    @Recover
    public <T> T recover(Exception e) {
        log.error("Retry exhausted. Failed to execute operation.", e);
        throw new RuntimeException("Retry exhausted", e);
    }
}
