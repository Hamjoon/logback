package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_SBTest {

    @Test
    public void testGetThrowable() {
        // Arrange: create a throwable and a StatusBase instance that holds it
        Exception expectedThrowable = new Exception("expected");
        StatusBase statusWithThrowable = new StatusBase(StatusBase.INFO, "message with throwable", expectedThrowable);

        // Act & Assert: the getter should return the same throwable instance
        assertSame("getThrowable() should return the throwable supplied via constructor",
                expectedThrowable, statusWithThrowable.getThrowable());

        // Arrange: create a StatusBase instance without a throwable
        StatusBase statusWithoutThrowable = new StatusBase(StatusBase.INFO, "message without throwable");

        // Act & Assert: the getter should return null when no throwable was set
        assertNull("getThrowable() should return null when no throwable was supplied",
                statusWithoutThrowable.getThrowable());
    }
}
