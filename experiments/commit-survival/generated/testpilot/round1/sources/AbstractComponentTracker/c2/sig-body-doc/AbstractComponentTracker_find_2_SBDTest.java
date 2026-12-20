package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBDTest {

    /**
     * Simple component used for testing.
     */
    private static class TestComponent {
        private final String name;

        TestComponent(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * for {@link TestComponent}.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<TestComponent> {

        @Override
        protected String getComponentKey(TestComponent component) {
            // In this simple scenario the key is the component's name.
            return component.getName();
        }

        @Override
        protected String getComponentName(TestComponent component) {
            // The name used for lookup is also the component's name.
            return component.getName();
        }
    }

    @Test
    public void testFind() {
        // Arrange: create tracker and a component, then register the component.
        TestComponentTracker tracker = new TestComponentTracker();
        TestComponent comp = new TestComponent("myComponent");
        tracker.add(comp);

        // Act & Assert: find should return the registered component.
        assertThat(tracker.find("myComponent"), Matchers.sameInstance(comp));

        // Act & Assert: searching for an unknown key should return null.
        assertNull(tracker.find("nonExistent"));
    }
}
