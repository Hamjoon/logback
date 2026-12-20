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
        // Arrange: create a specific cause
        Throwable expectedCause = new IllegalArgumentException("illegal argument");

        // Act: construct ScanException with a cause
        ScanException withCause = new ScanException("message with cause", expectedCause);

        // Assert: getCause() returns the exact same instance
        assertSame("The cause returned by getCause() should be the same instance passed to the constructor",
                expectedCause, withCause.getCause());

        // Act: construct ScanException without a cause
        ScanException withoutCause = new ScanException("message without cause");

        // Assert: getCause() should be null when no cause was supplied
        assertNull("The cause should be null when the exception is created without a cause",
                withoutCause.getCause());
    }
}
