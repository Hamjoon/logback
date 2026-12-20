package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_SBTest {

    /**
     * Verify that {@code removeStaleComponents(long)} actually removes entries whose
     * timestamp is older than the configured {@code staleComponentAge}.  The test
     * forces the removal interval to zero and the stale age to a tiny value so that
     * the removal logic is exercised deterministically.
     */
    @Test
    public void testRemoveStaleComponents() throws Exception {
        // ---- arrange ---------------------------------------------------------
        TestTracker tracker = new TestTracker();

        // make the removal interval zero so that the "too soon" guard never stops us
        setPrivateField(tracker, "removalInterval", 0L);
        // make stale age zero so that any component with a timestamp < now is stale
        setPrivateField(tracker, "staleComponentAge", 0L);
        // reset the last‑iteration timestamp so that the guard does not fire
        setPrivateField(tracker, "lastRemovalIterationTimestamp", 0L);

        long now = System.currentTimeMillis();

        // add two components with timestamps far in the past (they will be stale)
        tracker.addComponent("c1", "c1", now - 10_000);
        tracker.addComponent("c2", "c2", now - 20_000);

        // sanity check that they are present before removal
        assertEquals(2, tracker.getComponents().size());

        // ---- act -------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // ---- assert ----------------------------------------------------------
        // after removal both maps must be empty because both entries are stale
        assertTrue("main component map should be empty after stale removal",
                tracker.getComponents().isEmpty());
        assertTrue("lingerers map should be empty after stale removal",
                tracker.getLingerers().isEmpty());
    }

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------

    /**
     * Simple concrete subclass exposing the protected maps for verification.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        @Override
        protected String getComponentName(String component) {
            // use the component string itself as its name
            return component;
        }

        Map<String, ComponentAndTimestamp<String>> getComponents() {
            return components;
        }

        Map<String, ComponentAndTimestamp<String>> getLingerers() {
            return lingerers;
        }
    }

    /**
     * Utility to set a private (or package‑private) field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
