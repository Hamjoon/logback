package ch.qos.logback.core.spi;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_STest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that tracks {@link String}
     * components. The component name is the string itself.
     *
     * This subclass exposes the protected API of {@link AbstractComponentTracker}
     * (addComponent, getComponent, removeStaleComponents) via public wrapper methods
     * and provides a simple {@code isComponentStale} implementation based on a
     * configurable TTL.  It also offers a {@code setTimestamp} helper that manipulates
     * the internal {@code timestampMap} via reflection – the map is private in the
     * upstream class.
     */
    private static class DummyTracker extends AbstractComponentTracker<String> {

        /** TTL used for the test (1 second). */
        private static final long TTL_MS = 1_000L;

        /** Helper to obtain the private {@code timestampMap} from the super‑class. */
        @SuppressWarnings("unchecked")
        private Map<String, Long> timestampMap() {
            try {
                Field f = AbstractComponentTracker.class.getDeclaredField("timestampMap");
                f.setAccessible(true);
                return (Map<String, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access timestampMap", e);
            }
        }

        /** Expose {@code addComponent} as a public method for the test. */
        public void add(String component) {
            super.addComponent(component);
        }

        /** Expose {@code getComponent} as a public method for the test. */
        public String get(String name) {
            return super.getComponent(name);
        }

        /** Expose {@code removeStaleComponents} as a public method for the test. */
        public void purgeStale(long now) {
            super.removeStaleComponents(now);
        }

        /** Allows the test to set an arbitrary timestamp for a component. */
        void setTimestamp(String name, long ts) {
            timestampMap().put(name, ts);
        }

        @Override
        protected String getComponentName(String component) {
            return component;
        }

        @Override
        protected boolean isComponentStale(String component) {
            String name = getComponentName(component);
            Long ts = timestampMap().get(name);
            // If we have no timestamp we consider it stale.
            if (ts == null) {
                return true;
            }
            // Stale when the elapsed time exceeds the test TTL.
            return System.currentTimeMillis() - ts > TTL_MS;
        }
    }

    @Test
    public void testRemoveStaleComponents() {
        // Arrange ------------------------------------------------------------
        DummyTracker tracker = new DummyTracker();

        // add two components – one will become stale, the other stays fresh
        tracker.add("comp1");
        tracker.add("comp2");

        long now = System.currentTimeMillis();

        // make "comp1" stale: its last‑access time is older than the TTL (1 s)
        long staleTime = now - 2_000L; // 2 seconds ago → definitely stale
        tracker.setTimestamp("comp1", staleTime);

        // keep "comp2" fresh: its last‑access time is exactly 'now'
        tracker.setTimestamp("comp2", now);

        // Act ----------------------------------------------------------------
        tracker.purgeStale(now);

        // Assert -------------------------------------------------------------
        // stale component must have been removed
        assertNull("Stale component should be removed", tracker.get("comp1"));

        // fresh component must still be present
        assertEquals("Fresh component must remain", "comp2", tracker.get("comp2"));
    }
}
