package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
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
        // expose the protected add/remove methods as public for the test
        public void addComponent(String component) {
            super.add(component);
        }

        public void removeComponent(String component) {
            super.remove(component);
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
