package ch.qos.logback.core.pattern;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link PatternLayoutBase#getInstanceConverterMap()}.
 */
public class PatternLayoutBase_getInstanceConverterMap_9_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} that
     * supplies a default converter map and makes {@code addConverter}
     * publicly accessible.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No formatting needed for the test.
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Start with an empty mutable map.
            return new HashMap<>();
        }

        /** Expose the protected {@code addConverter} method for the test. */
        @Override
        public void addConverter(String key, String className) {
            super.addConverter(key, className);
        }
    }

    /**
     * Verifies that {@code getInstanceConverterMap()} returns a non‑null,
     * mutable map that reflects changes made via {@code addConverter(...)}.
     */
    @Test
    public void testGetInstanceConverterMap() {
        // Create the concrete layout.
        TestPatternLayout layout = new TestPatternLayout();

        // The map should be non‑null immediately after construction.
        Map<String, String> map1 = layout.getInstanceConverterMap();
        assertNotNull("instanceConverterMap should not be null", map1);

        // It should be empty initially.
        assertTrue("instanceConverterMap should be empty initially", map1.isEmpty());

        // Keep a reference to the map and add a converter.
        Map<String, String> mapReference = map1;
        String key = "myKey";
        String converterClass = "ch.qos.logback.core.pattern.IdentityCompositeConverter";
        layout.addConverter(key, converterClass);

        // Retrieve the map again and verify it is the same instance.
        Map<String, String> map2 = layout.getInstanceConverterMap();
        assertSame("getInstanceConverterMap should return the same map instance", mapReference, map2);

        // The map should now contain the newly added entry.
        assertEquals("Map size should be 1 after adding a converter", 1, map2.size());
        assertEquals("Converter class name should match the one added",
                converterClass, map2.get(key));
    }
}
