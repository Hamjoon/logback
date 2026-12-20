package ch.qos.logback.core.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ScanException_getCause_Test {

    @Test
    void getCause_returnsNullWhenNoCauseProvided() {
        // given: a message and an exception created without a cause
        String message = "test message";
        ScanException exception = new ScanException(message);
        // when: retrieving the cause
        Throwable result = exception.getCause();
        // then: the cause must be null
        assertNull(result, "Cause should be null when not supplied via constructor");
    }

    @Test
    void getCause_returnsSuppliedCause() {
        // given: a message and a specific root cause
        String message = "test message with cause";
        Throwable expectedCause = new IllegalArgumentException("root cause");
        ScanException exception = new ScanException(message, expectedCause);
        // when: retrieving the cause
        Throwable result = exception.getCause();
        // then: the returned cause must be the same instance that was passed in
        assertSame(expectedCause, result, "Cause returned should be the same instance passed to the constructor");
    }
}
