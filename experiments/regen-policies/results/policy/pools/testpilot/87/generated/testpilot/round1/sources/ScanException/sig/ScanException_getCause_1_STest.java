package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ScanException#getCause()}.
 */
public class ScanException_getCause_1_STest {

    @Test
    public void testGetCause() {
        // Arrange: create a cause and a ScanException that wraps it
        Throwable expectedCause = new IllegalArgumentException("inner cause");
        ScanException exceptionWithCause = new ScanException("error with cause", expectedCause);

        // Act & Assert: the cause returned should be the same instance we passed in
        assertSame("The cause returned by getCause() should be the same instance supplied to the constructor",
                expectedCause, exceptionWithCause.getCause());

        // Arrange: create a ScanException without an explicit cause
        ScanException exceptionWithoutCause = new ScanException("error without cause");

        // Act & Assert: getCause() should return null when no cause was supplied
        assertNull("When no cause is supplied, getCause() should return null",
                exceptionWithoutCause.getCause());
    }
}
