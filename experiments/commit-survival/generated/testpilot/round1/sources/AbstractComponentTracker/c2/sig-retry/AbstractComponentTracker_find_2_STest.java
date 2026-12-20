package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_find_2_STest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} for {@link String}
     * components used only in this test.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        @Override
        protected String getComponentName(String component) {
            // In this test the component name is the string itself
            return component;
        }

        @Override
        protected boolean isComponentStale(String component) {
            // No component ever becomes stale in this test scenario
            return false;
        }

        /** Expose the protected {@code add} method for the test. */
        public void addComponent(String component) {
            super.add(component);
        }
    }

    @Test
    public void testFind() {
        // Create a concrete tracker for String components where the component name is the string itself
        StringTracker tracker = new StringTracker();

        // Add a known component
        String component = "myComponent";
        tracker.addComponent(component);

        // 1. Finding an existing component should return the component itself
        String found = tracker.find("myComponent");
        assertEquals("The tracker should return the component that was added", component, found);

        // 2. Finding a non‑existent key should return null
        assertNull("Finding an unknown key must return null", tracker.find("unknown"));

        // 3. Finding with a null key should also return null (defensive behavior)
        assertNull("Finding with a null key must return null", tracker.find(null));
    }
}
