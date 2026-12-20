package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_find_2_SBDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} for {@link String} components.
     * The component name is simply the string itself.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        @Override
        protected String getComponentName(String component) {
            return component;
        }

        @Override
        protected boolean isComponentStale(String component) {
            // Strings are immutable and never become stale in this simple test scenario.
            return false;
        }
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and register a component
        StringTracker tracker = new StringTracker();
        String key = "myKey";
        String component = "myComponent";
        tracker.add(key, component);

        // Act & Assert: existing key should return the component
        String found = tracker.find(key);
        assertSame("find should return the exact component that was added", component, found);

        // Act & Assert: unknown key should return null
        assertNull("find should return null for a key that was never added", tracker.find("unknownKey"));
    }
}
