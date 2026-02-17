package io.sumit.mysuperapp.util;

import org.springframework.dao.TransientDataAccessException;
import org.springframework.stereotype.Component;

import java.net.SocketTimeoutException;
import java.sql.SQLTransientException;

@Component
public class ErrorClassifier {

    public enum ErrorType {
        RETRIABLE,
        NON_RETRIABLE
    }

    public ErrorType classify(Throwable t) {
        if (t instanceof TransientDataAccessException ||
            t instanceof SQLTransientException ||
            t instanceof SocketTimeoutException) {
            return ErrorType.RETRIABLE;
        }
        // Add more retriable exceptions as needed
        return ErrorType.NON_RETRIABLE;
    }
}
