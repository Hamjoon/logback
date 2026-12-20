package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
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
     * Concrete subclass exposing the protected maps so we can populate them.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        void addToLive(String name, String component) {
            liveMap.put(name, new Entry<>(component, System.currentTimeMillis()));
        }

        void addToLinger(String name, String component) {
            lingerersMap.put(name, new Entry<>(component, System.currentTimeMillis()));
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
