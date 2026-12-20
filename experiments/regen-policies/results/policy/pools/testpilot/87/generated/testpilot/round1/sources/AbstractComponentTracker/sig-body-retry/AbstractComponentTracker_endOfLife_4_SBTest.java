package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBTest {

    /**
     * Concrete subclass that:
     * <ul>
     *   <li>exposes {@code startOfLife} as a public method</li>
     *   <li>exposes the internal {@code liveMap} and {@code lingerersMap} via reflection</li>
     *   <li>provides a simple {@code isComponentStale} implementation</li>
     * </ul>
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        @Override
        protected String getComponentName(Object component) {
            // simple name for testing purposes
            return component.toString();
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /** expose the protected {@code startOfLife} method */
        public void start(String key, Object component) {
            super.startOfLife(key, component);
        }

        /** expose the protected {@code endOfLife} method (already public in the super‑class) */
        public void end(String key) {
            super.endOfLife(key);
        }

        /** obtain the private {@code liveMap} field via reflection */
        @SuppressWarnings("unchecked")
        public Map<String, Object> getLiveMap() {
            return (Map<String, Object>) getField("liveMap");
        }

        /** obtain the private {@code lingerersMap} field via reflection */
        @SuppressWarnings("unchecked")
        public Map<String, Object> getLingerersMap() {
            return (Map<String, Object>) getField("lingerersMap");
        }

        /** retrieve the component stored inside a lingerer entry */
        public Object getLingerComponent(String key) {
            Object entry = getLingerersMap().get(key);
            if (entry == null) {
                return null;
            }
            // the entry type is a private static inner class named Entry
            try {
                Field compField = entry.getClass().getDeclaredField("component");
                compField.setAccessible(true);
                return compField.get(entry);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** generic helper to read a private field from the superclass */
        private Object getField(String fieldName) {
            try {
                Field f = AbstractComponentTracker.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testEndOfLife() {
        // Arrange
        TestTracker tracker = new TestTracker();
        String key = "testKey";
        Object component = new Object();

        // startOfLife puts an entry into liveMap
        tracker.start(key, component);
        assertTrue("liveMap should contain the key after startOfLife",
                tracker.getLiveMap().containsKey(key));
        assertFalse("lingerersMap should be empty before endOfLife",
                tracker.getLingerersMap().containsKey(key));

        // Act
        tracker.end(key);

        // Assert
        // The entry must have been removed from liveMap
        assertFalse("liveMap should no longer contain the key after endOfLife",
                tracker.getLiveMap().containsKey(key));

        // The entry must now be present in lingerersMap
        assertTrue("lingerersMap should contain the key after endOfLife",
                tracker.getLingerersMap().containsKey(key));

        // Verify that the stored entry still references the original component
        Object lingerComponent = tracker.getLingerComponent(key);
        assertNotNull("Lingerer entry should not be null", lingerComponent);
        assertSame("Component stored in lingerer entry should be the original component",
                component, lingerComponent);
    }
}
