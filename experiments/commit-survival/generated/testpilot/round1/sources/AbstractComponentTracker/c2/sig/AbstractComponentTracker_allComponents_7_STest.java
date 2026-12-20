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

    @Test
    public void testAllComponents() {
        // Concrete tracker for String components – the component name is the string itself.
        class StringTracker extends AbstractComponentTracker<String> {
            @Override
            protected String getComponentName(String component) {
                return component;
            }
        }

        StringTracker tracker = new StringTracker();

        // 1. Initially the tracker should be empty.
        assertTrue("Tracker should start empty", tracker.allComponents().isEmpty());

        // 2. Add a few components.
        tracker.addComponent("alpha");
        tracker.addComponent("beta");
        tracker.addComponent("gamma");

        // 3. Verify that allComponents returns exactly the added components.
        Collection<String> components = tracker.allComponents();
        assertThat("All added components must be present",
                components, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertEquals("There must be three components", 3, components.size());

        // 4. Remove one component and ensure the collection reflects the change.
        tracker.removeComponent("beta");
        Collection<String> afterRemoval = tracker.allComponents();
        assertThat("Removed component must disappear",
                afterRemoval, Matchers.containsInAnyOrder("alpha", "gamma"));
        assertThat("Removed component must not be present",
                afterRemoval, Matchers.not(Matchers.hasItem("beta")));

        // 5. The collection returned by allComponents should not allow external mutation
        //    to affect the internal state (implementation may return an unmodifiable view).
        try {
            afterRemoval.clear();
        } catch (UnsupportedOperationException ignored) {
            // Expected for unmodifiable collections.
        }
        // The tracker's internal state must remain unchanged.
        assertThat("Internal state must stay intact after attempted external clear",
                tracker.allComponents(), Matchers.containsInAnyOrder("alpha", "gamma"));
    }
}
