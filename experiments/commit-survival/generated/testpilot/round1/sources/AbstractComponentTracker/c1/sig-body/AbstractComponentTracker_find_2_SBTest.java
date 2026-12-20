package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link AbstractComponentTracker#find(String)} method.
 * The test verifies that a component added to the tracker can be retrieved
 * via {@code find} using the same key and that a non‑existent key returns {@code null}.
 */
public class AbstractComponentTracker_find_2_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code add} method
     * of {@link AbstractComponentTracker}.  The generic type is {@code Object}
     * for simplicity.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        /** expose the protected add method for the test */
        void addComponent(String key, Object component) {
            super.add(key, component);
        }
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and a mock component
        TestTracker tracker = new TestTracker();
        Object mockComponent = Mockito.mock(Object.class);
        String existingKey = "existingKey";

        // Act: add the component under a known key
        tracker.addComponent(existingKey, mockComponent);

        // Assert: the component can be retrieved with the same key
        assertSame("find should return the component that was added",
                mockComponent, tracker.find(existingKey));

        // Assert: a key that was never added yields null
        assertNull("find should return null for an unknown key",
                tracker.find("unknownKey"));
    }
}
