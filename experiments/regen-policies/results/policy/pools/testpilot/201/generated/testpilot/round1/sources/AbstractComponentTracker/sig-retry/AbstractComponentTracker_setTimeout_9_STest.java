package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractComponentTracker#setTimeout(long)}.
 * <p>
 * The test creates a minimal concrete subclass of {@code AbstractComponentTracker},
 * inspects the private {@code timeout} field via reflection and verifies that
 * {@code setTimeout} correctly updates its value.
 */
public class AbstractComponentTracker_setTimeout_9_STest {

    /**
     * A tiny concrete implementation of {@link AbstractComponentTracker} that
     * provides no‑op implementations for the abstract methods. This allows us
     * to instantiate the abstract class and exercise {@code setTimeout}.
     */
    private static class DummyTracker extends AbstractComponentTracker<Object> {
        @Override
        protected void addComponent(Object component) {
            // no‑op
        }

        @Override
        protected void removeComponent(Object component) {
            // no‑op
        }

        @Override
        protected Object getComponent(String name) {
            return null;
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test the component is never considered stale.
            return false;
        }
    }

    @Test
    public void testSetTimeout() throws Exception {
        // Arrange: create the tracker and obtain the private 'timeout' field.
        DummyTracker tracker = new DummyTracker();
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);

        // Assert the default timeout is a non‑negative value (the exact constant may vary across versions).
        long defaultTimeout = (Long) timeoutField.get(tracker);
        assertTrue("Default timeout should be non‑negative", defaultTimeout >= 0);

        // Act: set a new timeout value.
        long newTimeout = 12345L;
        tracker.setTimeout(newTimeout);

        // Assert: the private field has been updated to the new value.
        long updatedTimeout = (Long) timeoutField.get(tracker);
        assertEquals("Timeout should be updated to the value passed to setTimeout()", newTimeout, updatedTimeout);
    }
}
