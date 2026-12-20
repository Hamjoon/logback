package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_STest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that tracks {@link String}
     * components. The component name is the string itself.
     */
    private static class DummyTracker extends AbstractComponentTracker<String> {

        @Override
        protected String getComponentName(String component) {
            return component;
        }

        /**
         * Helper used by the test to manipulate the internal timestamp map.
         *
         * @param name component name
         * @param ts   timestamp to associate with the component
         */
        void setTimestamp(String name, long ts) {
            // The timestamp map is declared {@code protected} in AbstractComponentTracker,
            // therefore it is directly accessible from the subclass.
            this.timestampMap.put(name, ts);
        }
    }

    @Test
    public void testRemoveStaleComponents() {
        // Arrange ------------------------------------------------------------
        DummyTracker tracker = new DummyTracker();

        // add two components – one will become stale, the other stays fresh
        tracker.addComponent("comp1");
        tracker.addComponent("comp2");

        long now = System.currentTimeMillis();

        // make "comp1" stale: its last‑access time is older than the TTL
        long staleTime = now - CoreConstants.DEFAULT_COMPONENT_TTL - 1;
        tracker.setTimestamp("comp1", staleTime);

        // keep "comp2" fresh: its last‑access time is exactly 'now'
        tracker.setTimestamp("comp2", now);

        // Act ----------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // Assert -------------------------------------------------------------
        // stale component must have been removed
        assertNull("Stale component should be removed", tracker.getComponent("comp1"));

        // fresh component must still be present
        assertEquals("Fresh component must remain", "comp2", tracker.getComponent("comp2"));
    }
}
