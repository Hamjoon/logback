package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ScanException_getCause_1_SBTest {

    @Test
    public void testGetCause() {
        // Arrange: create a cause throwable
        Throwable expectedCause = new RuntimeException("root cause");

        // Act: construct ScanException with a cause and retrieve it
        ScanException exceptionWithCause = new ScanException("message with cause", expectedCause);
        Throwable actualCause = exceptionWithCause.getCause();

        // Assert: the cause returned matches the one supplied
        assertSame("The cause returned by getCause() should be the same instance passed to the constructor",
                expectedCause, actualCause);

        // Also verify that a ScanException created without a cause returns null
        ScanException exceptionWithoutCause = new ScanException("message without cause");
        assertNull("getCause() should return null when no cause is supplied", exceptionWithoutCause.getCause());
    }
}
