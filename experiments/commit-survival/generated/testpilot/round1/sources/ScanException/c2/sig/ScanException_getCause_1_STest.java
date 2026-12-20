package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ScanException_getCause_1_STest {

    @Test
    public void testGetCause() {
        // Arrange: create a cause throwable
        Throwable cause = new IllegalArgumentException("illegal argument");

        // Act: construct ScanException with a cause
        ScanException exceptionWithCause = new ScanException("scan failed", cause);

        // Assert: getCause should return the same instance that was supplied
        assertSame("The cause returned by getCause() should be the same as the one passed to the constructor",
                cause, exceptionWithCause.getCause());

        // Act: construct ScanException without a cause
        ScanException exceptionWithoutCause = new ScanException("scan failed");

        // Assert: getCause should be null when no cause was supplied
        assertNull("The cause should be null when the exception is created without a cause",
                exceptionWithoutCause.getCause());
    }
}
