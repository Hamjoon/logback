package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBTest {

    /**
     * Simple component implementation used only for the test.
     */
    private static class TestComponent {
        private final String name;

        TestComponent(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testFind() {
        // Create a component instance with a known name
        TestComponent component = new TestComponent("myComponent");

        // Instantiate a concrete tracker (using a raw type to avoid the missing Component interface)
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test components never become stale
                return false;
            }
        };

        // Register the component
        tracker.add(component);

        // 1. Verify that a lookup for the registered name returns the component
        Object found = tracker.find("myComponent");
        assertSame("find should return the component that was added", component, found);

        // 2. Verify that a lookup for an unknown name returns null
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
