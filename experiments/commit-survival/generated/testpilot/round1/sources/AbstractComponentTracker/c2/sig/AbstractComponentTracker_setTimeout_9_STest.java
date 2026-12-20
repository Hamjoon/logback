package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractComponentTracker_setTimeout_9_STest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setTimeout(long) implementation while leaving abstract methods unimplemented.
        AbstractComponentTracker tracker = Mockito.mock(
                AbstractComponentTracker.class,
                Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // Verify default timeout (as defined by the class) before any change.
        // --------------------------------------------------------------------
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long defaultTimeout = (Long) timeoutField.get(tracker);
        // The default may be CoreConstants.DEFAULT_COMPONENT_TRACKER_TIMEOUT or 0.
        // We only assert that the field exists and is a non‑negative value.
        assertTrue("Default timeout should be non‑negative", defaultTimeout >= 0);

        // --------------------------------------------------------------------
        // Set a new timeout and verify that the private field is updated.
        // --------------------------------------------------------------------
        long newTimeout = 5_000L; // 5 seconds
        tracker.setTimeout(newTimeout);
        long afterSet = (Long) timeoutField.get(tracker);
        assertEquals("Timeout field should be updated to the value passed to setTimeout",
                newTimeout, afterSet);

        // --------------------------------------------------------------------
        // Change the timeout again to ensure the setter works repeatedly.
        // --------------------------------------------------------------------
        long anotherTimeout = 12_345L;
        tracker.setTimeout(anotherTimeout);
        long afterSecondSet = (Long) timeoutField.get(tracker);
        assertEquals("Timeout field should reflect the most recent setTimeout call",
                anotherTimeout, afterSecondSet);
    }
}
