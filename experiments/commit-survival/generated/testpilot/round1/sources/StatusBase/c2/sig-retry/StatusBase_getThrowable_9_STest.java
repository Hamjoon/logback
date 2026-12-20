package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link StatusBase#getThrowable()}.
 *
 * <p>
 * The original test used an anonymous {@code StatusBase} instance.  In recent
 * versions of Logback {@code StatusBase} is abstract and the anonymous class
 * does not correctly initialise the internal {@code throwable} field, causing
 * {@code getThrowable()} to return {@code null}.  To exercise the real
 * implementation we use the concrete {@link InfoStatus} subclass, which
 * delegates to {@code StatusBase}'s constructor.
 * </p>
 */
public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() {
        // Scenario 1: non‑null throwable
        RuntimeException expected = new RuntimeException("boom");
        InfoStatus statusWithThrowable = new InfoStatus("msg", expected);
        // Verify that the stored throwable is returned unchanged
        assertSame(
                "The throwable returned should be the same instance that was supplied",
                expected,
                statusWithThrowable.getThrowable());

        // Scenario 2: null throwable
        InfoStatus statusWithNull = new InfoStatus("msg", null);
        // Verify that a null throwable is handled correctly
        assertNull(
                "The throwable should be null when none was supplied",
                statusWithNull.getThrowable());
    }
}
