package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ScanException_getCause_1_SBTest {

    @Test
    public void testGetCause() {
        // Arrange: create a cause and a ScanException that wraps it
        IllegalArgumentException cause = new IllegalArgumentException("invalid argument");
        ScanException exceptionWithCause = new ScanException("error with cause", cause);

        // Act & Assert: getCause should return the exact same Throwable instance
        assertThat(exceptionWithCause.getCause(), Matchers.sameInstance(cause));

        // Arrange: create a ScanException without a cause
        ScanException exceptionWithoutCause = new ScanException("error without cause");

        // Act & Assert: getCause should be null when no cause was supplied
        assertNull(exceptionWithoutCause.getCause());
    }
}
