package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() {
        // non‑null throwable
        RuntimeException cause = new RuntimeException("boom");
        StatusBase statusWithThrowable = new StatusBase(Status.ERROR, "error occurred", cause);
        assertSame("The throwable returned should be the same instance that was passed to the constructor",
                cause, statusWithThrowable.getThrowable());

        // null throwable
        StatusBase statusWithoutThrowable = new StatusBase(Status.WARN, "just a warning", null);
        assertNull("When no throwable is supplied, getThrowable() must return null",
                statusWithoutThrowable.getThrowable());
    }
}
