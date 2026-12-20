package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_SBTest {

    @Test
    public void testGetThrowable() {
        // Arrange: create a throwable and a StatusBase instance with it
        IllegalArgumentException cause = new IllegalArgumentException("boom");
        StatusBase statusWithThrowable = new StatusBase(StatusBase.ERROR, "error with cause", cause);

        // Act & Assert: the getter should return the exact throwable we passed
        assertSame("The throwable returned should be the same instance that was set",
                cause, statusWithThrowable.getThrowable());

        // Arrange: create a StatusBase instance without a throwable
        StatusBase statusWithoutThrowable = new StatusBase(StatusBase.INFO, "info without cause");

        // Act & Assert: the getter should return null when no throwable was supplied
        assertNull("The throwable should be null when none was provided",
                statusWithoutThrowable.getThrowable());
    }
}
