package ch.qos.logback.core.spi;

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

        @Override
        protected boolean isComponentStale(TestComponent component) {
            // For the purpose of this test components never become stale.
            return false;
        }

        /**
         * Adds a component to the underlying tracker storage.
         * <p>
         * The concrete {@code AbstractComponentTracker} implementation keeps
         * its components in a map called {@code componentMap}.  The field is
         * package‑private in the Logback source, so we access it via reflection
         * to stay compatible with any visibility level.
         * </p>
         *
         * @param component the component to register
         */
        public void add(TestComponent component) {
            if (component == null) {
                return;
            }
            String key = getComponentKey(component);
            if (key == null) {
                return;
            }
            try {
                java.lang.reflect.Field mapField = AbstractComponentTracker.class
                        .getDeclaredField("componentMap");
                mapField.setAccessible(true);
                @SuppressWarnings("unchecked")
                java.util.Map<String, TestComponent> map =
                        (java.util.Map<String, TestComponent>) mapField.get(this);
                map.put(key, component);
            } catch (Exception e) {
                throw new RuntimeException("Unable to add component to tracker", e);
            }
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
