package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_SBTest {

    @Test
    public void testGetThrowable() {
        // Arrange: create a throwable and a concrete StatusBase subclass instance with it
        IllegalArgumentException cause = new IllegalArgumentException("boom");
        // ErrorStatus is a concrete subclass of StatusBase that accepts a Throwable
        StatusBase statusWithThrowable = new ErrorStatus("error with cause", null, cause);

        // Act & Assert: the getter should return the exact throwable we passed
        assertSame("The throwable returned should be the same instance that was set",
                cause, statusWithThrowable.getThrowable());

        // Arrange: create a concrete StatusBase subclass instance without a throwable
        // InfoStatus is a concrete subclass of StatusBase that does not have a Throwable
        StatusBase statusWithoutThrowable = new InfoStatus("info without cause", null);

        // Act & Assert: the getter should return null when no throwable was supplied
        assertNull("The throwable should be null when none was provided",
                statusWithoutThrowable.getThrowable());
    }
}
