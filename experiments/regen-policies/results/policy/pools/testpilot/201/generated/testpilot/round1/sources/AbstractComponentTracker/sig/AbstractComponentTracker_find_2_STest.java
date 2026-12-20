package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_find_2_STest {

    /**
     * Concrete subclass that exposes the protected {@code add} method so that we can
     * populate the tracker for testing {@code find}.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        void addComponent(String key, Object component) {
            // {@code add} is protected in the abstract class; we simply delegate to it.
            add(key, component);
        }
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and add a known component.
        TestTracker tracker = new TestTracker();
        Object expected = new Object();
        tracker.addComponent("knownKey", expected);

        // Act & Assert: the component can be retrieved with the same key.
        Object actual = tracker.find("knownKey");
        assertSame("find should return the component that was added for the key", expected, actual);

        // Act & Assert: a non‑existent key yields null.
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
