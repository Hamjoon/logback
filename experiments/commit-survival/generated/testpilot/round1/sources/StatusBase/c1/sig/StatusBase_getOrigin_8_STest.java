package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getOrigin()}.
 */
public class StatusBase_getOrigin_8_STest {

    @Test
    public void testGetOrigin() {
        // Create a concrete instance of the abstract StatusBase
        StatusBase status = new StatusBase() {
            @Override
            public void add(Status status) {
                // No‑op for testing
            }
        };

        // 1. By default the origin should be null
        assertNull("Origin should be null before it is set", status.getOrigin());

        // 2. After setting a concrete object, getOrigin must return the same reference
        Object origin = new Object();
        status.setOrigin(origin);
        assertSame("Origin should be the same object that was set", origin, status.getOrigin());

        // 3. Verify that a Mockito mock works the same way
        Object mockOrigin = Mockito.mock(Object.class);
        status.setOrigin(mockOrigin);
        assertSame("Origin should be the mock object that was set", mockOrigin, status.getOrigin());
    }
}
