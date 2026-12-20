package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#getInstanceConverterMap()}.
 */
public class PatternLayoutBase_getInstanceConverterMap_9_SBTest {

    /**
     * Verifies that {@code getInstanceConverterMap()} returns a non‑null,
     * mutable map that reflects changes made via {@code addConverter(...)}.
     */
    @Test
    public void testGetInstanceConverterMap() {
        // Create a minimal concrete subclass of PatternLayoutBase.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual formatting needed for this test.
                return null;
            }
        };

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
