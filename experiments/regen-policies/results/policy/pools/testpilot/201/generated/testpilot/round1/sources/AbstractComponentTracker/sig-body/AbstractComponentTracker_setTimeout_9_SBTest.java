package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setTimeout(long)}.
 */
public class AbstractComponentTracker_setTimeout_9_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * required for instantiation in the test.
     */
    private static class DummyTracker extends AbstractComponentTracker {
        // No‑op implementations of the abstract API – they are irrelevant for this test.
        @Override public void addComponent(Object component) {}
        @Override public void removeComponent(Object component) {}
        @Override public void start() {}
        @Override public void stop() {}
    }

    @Test
    public void testSetTimeout() throws Exception {
        // Arrange: create a tracker and verify the default timeout.
        DummyTracker tracker = new DummyTracker();

        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long defaultTimeout = (Long) timeoutField.get(tracker);
        assertEquals("Default timeout should match CoreConstants.DEFAULT_SHUTDOWN_TIMEOUT",
                CoreConstants.DEFAULT_SHUTDOWN_TIMEOUT, defaultTimeout);

        // Act: set a new timeout value.
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);

        // Assert: the internal timeout field reflects the new value.
        long actualTimeout = (Long) timeoutField.get(tracker);
        assertEquals("Timeout should be updated by setTimeout()", newTimeout, actualTimeout);
    }
}
