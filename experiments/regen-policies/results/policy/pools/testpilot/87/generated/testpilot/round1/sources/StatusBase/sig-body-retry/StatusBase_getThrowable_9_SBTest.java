package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_SBTest {

    @Test
    public void testGetThrowable() {
        // Arrange: create a throwable and a concrete Status instance that holds it
        Exception expectedThrowable = new Exception("expected");
        // InfoStatus is a concrete subclass of StatusBase
        StatusBase statusWithThrowable = new InfoStatus(StatusBase.INFO, "message with throwable", expectedThrowable);

        // Act & Assert: the getter should return the same throwable instance
        assertSame(
                "getThrowable() should return the throwable supplied via constructor",
                expectedThrowable,
                statusWithThrowable.getThrowable()
        );

        // Arrange: create a concrete Status instance without a throwable
        StatusBase statusWithoutThrowable = new InfoStatus(StatusBase.INFO, "message without throwable");

        // Act & Assert: the getter should return null when no throwable was set
        assertNull(
                "getThrowable() should return null when no throwable was supplied",
                statusWithoutThrowable.getThrowable()
        );
    }
}
