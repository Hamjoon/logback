package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getThrowable()}.
 */
public class StatusBase_getThrowable_9_STest {

    @Test
    public void testGetThrowable() {
        // Scenario 1: non‑null throwable
        RuntimeException expected = new RuntimeException("boom");
        StatusBase statusWithThrowable = new StatusBase(0, "msg", expected) {
            // No additional behaviour needed
        };
        // Verify that the stored throwable is returned unchanged
        assertSame("The throwable returned should be the same instance that was supplied",
                expected, statusWithThrowable.getThrowable());

        // Scenario 2: null throwable
        StatusBase statusWithNull = new StatusBase(0, "msg", null) {
            // No additional behaviour needed
        };
        // Verify that a null throwable is handled correctly
        assertNull("The throwable should be null when none was supplied", statusWithNull.getThrowable());
    }
}
