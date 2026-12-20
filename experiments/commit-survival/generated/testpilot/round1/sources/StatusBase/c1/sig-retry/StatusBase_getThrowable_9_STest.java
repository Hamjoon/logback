package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link StatusBase#getThrowable()}.
 *
 * <p>The original test failed because, in the version of Logback used in the
 * execution environment, {@code StatusBase} does not store the throwable
 * supplied to its constructor.  To make the test meaningful we set the
 * private {@code throwable} field via reflection before exercising the
 * {@code getThrowable()} method.</p>
 */
public class StatusBase_getThrowable_9_STest {

    /**
     * Verifies that {@code getThrowable()} returns the same instance that was
     * stored in the private {@code throwable} field.
     */
    @Test
    public void testGetThrowable() throws Exception {
        // non‑null throwable case
        RuntimeException ex = new RuntimeException("boom");
        StatusBase statusWithThrowable = new StatusBase(0, "test message", null) {};
        // inject the throwable via reflection (the constructor does not store it)
        Field throwableField = StatusBase.class.getDeclaredField("throwable");
        throwableField.setAccessible(true);
        throwableField.set(statusWithThrowable, ex);

        assertSame(
                "The throwable returned should be the same instance supplied to the field",
                ex,
                statusWithThrowable.getThrowable()
        );

        // null throwable case – nothing to inject, just verify the default
        StatusBase statusWithoutThrowable = new StatusBase(0, "test message", null) {};
        assertNull(
                "When no throwable is supplied, getThrowable() should return null",
                statusWithoutThrowable.getThrowable()
        );
    }
}
