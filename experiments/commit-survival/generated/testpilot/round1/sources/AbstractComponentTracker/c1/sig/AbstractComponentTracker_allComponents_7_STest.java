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
public class AbstractComponentTracker_allComponents_7_STest {

    /**
     * A concrete tracker for {@link String} components that simply exposes the
     * protected {@code add} and {@code remove} methods of {@link AbstractComponentTracker}.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        void addComponent(String component) {
            add(component);
        }

        void removeComponent(String component) {
            remove(component);
        }
    }

    @Test
    public void testAllComponents() {
        // Arrange – create a tracker and add two components.
        StringTracker tracker = new StringTracker();
        tracker.addComponent("first");
        tracker.addComponent("second");

        // Act – obtain the collection of all components.
        Collection<String> components = tracker.allComponents();

        // Assert – the collection contains exactly the added components.
        assertThat(components, Matchers.containsInAnyOrder("first", "second"));
        assertEquals(2, components.size());

        // Assert – the returned collection is unmodifiable.
        try {
            components.add("third");
            fail("Expected UnsupportedOperationException when modifying the collection returned by allComponents()");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Act – remove one component and verify the collection reflects the change.
        tracker.removeComponent("first");
        Collection<String> afterRemoval = tracker.allComponents();

        assertThat(afterRemoval, Matchers.contains("second"));
        assertEquals(1, afterRemoval.size());

        // The previously obtained collection should not be affected by the removal
        // (it is a snapshot or an unmodifiable view).
        assertThat(components, Matchers.containsInAnyOrder("first", "second"));
    }
}
