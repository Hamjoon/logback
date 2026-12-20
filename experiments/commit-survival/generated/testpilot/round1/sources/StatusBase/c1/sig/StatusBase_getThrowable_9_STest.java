package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() {
        // non‑null throwable case
        RuntimeException ex = new RuntimeException("boom");
        StatusBase statusWithThrowable = new StatusBase(0, "test message", ex) {};
        assertSame("The throwable returned should be the same instance supplied to the constructor",
                ex, statusWithThrowable.getThrowable());

        // null throwable case
        StatusBase statusWithoutThrowable = new StatusBase(0, "test message", null) {};
        assertNull("When no throwable is supplied, getThrowable() should return null",
                statusWithoutThrowable.getThrowable());
    }
}
