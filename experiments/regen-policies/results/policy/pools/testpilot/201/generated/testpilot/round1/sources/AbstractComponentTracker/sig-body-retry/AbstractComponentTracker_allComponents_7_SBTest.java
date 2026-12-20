package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;

/**
 * Tests for {@link AbstractComponentTracker#allComponents()}.
 */
public class AbstractComponentTracker_allComponents_7_SBTest {

    /**
     * Concrete subclass exposing the necessary functionality.
     * <p>
     * {@link AbstractComponentTracker} requires an implementation of
     * {@code isComponentStale(String)} and hides its {@code Entry} class.
     * Instead of accessing the internal maps directly we use the public
     * {@code addComponent} and {@code removeComponent} methods to populate the
     * live and lingerer maps.
     * </p>
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        /** All components are considered non‑stale for the purpose of this test. */
        @Override
        protected boolean isComponentStale(String name) {
            return false;
        }

        /** Adds a component to the live map. */
        void addToLive(String name, String component) {
            addComponent(name, component);
        }

        /** Adds a component to the lingerer map (by first adding it live and then removing it). */
        void addToLinger(String name, String component) {
            addComponent(name, component);
            removeComponent(name);   // moves the entry from liveMap to lingerersMap
        }
    }

    @Test
    public void testAllComponents() {
        // Arrange: create tracker and populate both live and lingerer maps
        TestTracker tracker = new TestTracker();
        tracker.addToLive("live1", "LiveComponent1");
        tracker.addToLive("live2", "LiveComponent2");
        tracker.addToLinger("linger1", "LingerComponent1");

        // Act: retrieve all components
        Collection<String> allComponents = tracker.allComponents();

        // Assert: collection contains exactly the three components, regardless of order
        assertEquals("Expected three components in the collection", 3, allComponents.size());
        assertThat(allComponents,
                Matchers.containsInAnyOrder("LiveComponent1", "LiveComponent2", "LingerComponent1"));
    }
}
