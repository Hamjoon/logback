package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Minimal {@code Component} interface used only when the real one is not
 * available on the class‑path. It matches the contract expected by
 * {@link AbstractComponentTracker}.
 */
interface Component {
    String getName();
    void setName(String name);
}

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBDTest {

    /**
     * Simple {@link Component} implementation used for testing.
     */
    private static class SimpleComponent implements Component {
        private String name;

        SimpleComponent(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testFind() {
        // Create a concrete instance of the abstract tracker.
        AbstractComponentTracker<Component> tracker = new AbstractComponentTracker<Component>() {
            // The tracker needs to know when a component is stale; for this test
            // we never consider a component stale.
            @Override
            protected boolean isComponentStale(Component component) {
                return false;
            }
        };

        // Component that will be added to the tracker.
        Component comp = new SimpleComponent("myComponent");

        // Add the component – the add method is defined in AbstractComponentTracker.
        tracker.add(comp);

        // Positive case: the component can be retrieved by its name.
        Component found = tracker.find("myComponent");
        assertNotNull("Component should be found", found);
        assertThat("Returned component should be the same instance that was added",
                found, sameInstance(comp));

        // Negative case: a non‑existent key returns null.
        assertNull("Non‑existent key should return null", tracker.find("unknown"));
    }
}
