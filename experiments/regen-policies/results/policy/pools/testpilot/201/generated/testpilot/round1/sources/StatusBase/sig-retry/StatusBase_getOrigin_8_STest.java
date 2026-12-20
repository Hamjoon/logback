package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusBase#getOrigin()}.
 */
public class StatusBase_getOrigin_8_STest {

    @Test
    public void testGetOrigin() {
        // ---- scenario 1: origin supplied via constructor ----
        Object expectedOrigin = new Object();
        // StatusBase is abstract, so we create an anonymous concrete subclass.
        // The constructor signature is (int level, String message, Object origin)
        StatusBase statusWithOrigin = new StatusBase(0, "test message", expectedOrigin) {
            // no additional behaviour needed
        };
        // Verify that the origin returned is exactly the same instance we passed.
        assertThat(statusWithOrigin.getOrigin(), Matchers.sameInstance(expectedOrigin));

        // ---- scenario 2: no origin supplied (null origin) ----
        // Use the same constructor but pass null for the origin.
        StatusBase statusWithoutOrigin = new StatusBase(0, "test message", null) {
            // no additional behaviour needed
        };
        // The origin should be null.
        assertNull(statusWithoutOrigin.getOrigin());
    }
}
