package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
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
        StatusBase statusWithOrigin = new StatusBase(expectedOrigin) {
            // no additional behaviour needed
        };
        // Verify that the origin returned is exactly the same instance we passed.
        assertThat(statusWithOrigin.getOrigin(), Matchers.sameInstance(expectedOrigin));

        // ---- scenario 2: no origin supplied (default constructor) ----
        StatusBase statusWithoutOrigin = new StatusBase() {
            // no additional behaviour needed
        };
        // The default origin should be null.
        assertNull(statusWithoutOrigin.getOrigin());
    }
}
