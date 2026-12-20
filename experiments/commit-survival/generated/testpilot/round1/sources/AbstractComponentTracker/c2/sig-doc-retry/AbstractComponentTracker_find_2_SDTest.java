package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SDTest {

    /**
     * Simple component used for the test.
     */
    private static class DummyComponent {
        final String name;

        DummyComponent(String name) {
            this.name = name;
        }
    }

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that works with {@link DummyComponent}.
     */
    private static class DummyComponentTracker extends AbstractComponentTracker<DummyComponent> {
        @Override
        protected String getComponentName(DummyComponent component) {
            return component.name;
        }

        /**
         * For the purpose of this test components never become stale.
         */
        @Override
        protected boolean isComponentStale(DummyComponent component) {
            return false;
        }
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and a component, then register the component.
        DummyComponentTracker tracker = new DummyComponentTracker();
        DummyComponent component = new DummyComponent("myKey");
        tracker.add(component); // add is defined in AbstractComponentTracker

        // Act & Assert: the component can be retrieved by its key.
        assertSame("find should return the component that was added",
                component, tracker.find("myKey"));

        // Act & Assert: a non‑existent key yields null.
        assertNull("find should return null for an unknown key",
                tracker.find("unknownKey"));
    }
}
