package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for {@link AbstractComponentTracker#find(String)}.
 *
 * <p>The abstract class requires an implementation of {@code isComponentStale},
 * and the protected {@code add} method is not available in the version of
 * Logback used for these tests.  This concrete subclass therefore:
 *
 * <ul>
 *   <li>provides a trivial {@code isComponentStale} implementation that never
 *       treats a component as stale, and</li>
 *   <li>exposes an {@code addComponent} method that inserts a component into the
 *       internal map via reflection.</li>
 * </ul>
 *
 * The test then verifies that {@code find} returns the component that was
 * added and returns {@code null} for an unknown key.
 */
public class AbstractComponentTracker_find_2_STest {

    /**
     * Concrete subclass that implements the abstract method and allows us to
     * add components for testing.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        /** Components are never considered stale for the purpose of this test. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /**
         * Inserts a component into the tracker's internal map using reflection.
         *
         * @param key       the key under which the component should be stored
         * @param component the component to store
         */
        void addComponent(String key, Object component) {
            try {
                // The field name in the current Logback version is "componentMap".
                // If that changes, we fall back to "components".
                Field mapField;
                try {
                    mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
                } catch (NoSuchFieldException nsfe) {
                    mapField = AbstractComponentTracker.class.getDeclaredField("components");
                }
                mapField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) mapField.get(this);
                map.put(key, component);
            } catch (Exception e) {
                throw new RuntimeException("Unable to add component via reflection", e);
            }
        }
    }

    @Test
    public void testFind() {
        // Arrange: create a tracker and add a known component.
        TestTracker tracker = new TestTracker();
        Object expected = new Object();
        tracker.addComponent("knownKey", expected);

        // Act & Assert: the component can be retrieved with the same key.
        Object actual = tracker.find("knownKey");
        assertSame("find should return the component that was added for the key", expected, actual);

        // Act & Assert: a non‑existent key yields null.
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
