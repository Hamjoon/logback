package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() {
        // non‑null throwable
        RuntimeException cause = new RuntimeException("boom");
        // Use a concrete subclass of StatusBase (ErrorStatus) that accepts a throwable.
        ErrorStatus statusWithThrowable = new ErrorStatus("error occurred", new Object(), cause);
        assertSame(
                "The throwable returned should be the same instance that was passed to the constructor",
                cause,
                statusWithThrowable.getThrowable()
        );

        // null throwable
        // Use a concrete subclass of StatusBase (WarnStatus) that does not receive a throwable.
        WarnStatus statusWithoutThrowable = new WarnStatus("just a warning", new Object());
        assertNull(
                "When no throwable is supplied, getThrowable() must return null",
                statusWithoutThrowable.getThrowable()
        );
    }
}
