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
        // Arrange: create a cause throwable
        Throwable expectedCause = new IllegalArgumentException("invalid argument");

        // Act: create a ScanException with the cause
        ScanException withCause = new ScanException("error with cause", expectedCause);

        // Assert: getCause should return the same instance we passed in
        assertSame("The cause returned by getCause() should be the one supplied to the constructor",
                expectedCause, withCause.getCause());

        // Act: create a ScanException without a cause
        ScanException withoutCause = new ScanException("error without cause");

        // Assert: getCause should be null when no cause was supplied
        assertNull("getCause() should return null when the exception was constructed without a cause",
                withoutCause.getCause());
    }
}
