package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;

/**
 * Tests for {@link AbstractComponentTracker#allComponents()}.
 */
public class AbstractComponentTracker_allComponents_7_STest {

    /**
     * Simple concrete tracker for {@link String} components used in the test.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        /**
         * In this test we never consider a component stale, so always return {@code false}.
         */
        @Override
        protected boolean isComponentStale(String component) {
            return false;
        }

        /**
         * Expose the protected {@code addComponent} method of {@link AbstractComponentTracker}
         * as a public method for the test.
         */
        public void addComponent(String component) {
            // the concrete implementation in AbstractComponentTracker is named
            // {@code addComponent}, not {@code add}.
            super.addComponent(component);
        }

        /**
         * Expose the protected {@code removeComponent} method of {@link AbstractComponentTracker}
         * as a public method for the test.
         */
        public void removeComponent(String component) {
            // the concrete implementation in AbstractComponentTracker is named
            // {@code removeComponent}, not {@code remove}.
            super.removeComponent(component);
        }
    }

    @Test
    public void testAllComponents() {
        StringTracker tracker = new StringTracker();

        String compA = "componentA";
        String compB = "componentB";

        // add two components and verify they are reported
        tracker.addComponent(compA);
        tracker.addComponent(compB);
        Collection<String> all = tracker.allComponents();

        assertEquals("Tracker should contain two components after additions", 2, all.size());
        assertTrue("Tracker should contain componentA", all.contains(compA));
        assertTrue("Tracker should contain componentB", all.contains(compB));

        // remove one component and verify the collection reflects the change
        tracker.removeComponent(compA);
        Collection<String> afterRemoval = tracker.allComponents();

        assertEquals("Tracker should contain one component after removal", 1, afterRemoval.size());
        assertFalse("Tracker should no longer contain componentA", afterRemoval.contains(compA));
        assertTrue("Tracker should still contain componentB", afterRemoval.contains(compB));
    }
}
