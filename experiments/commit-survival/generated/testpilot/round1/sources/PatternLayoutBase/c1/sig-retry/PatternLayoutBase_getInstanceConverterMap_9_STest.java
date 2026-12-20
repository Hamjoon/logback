package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link PatternLayoutBase#getInstanceConverterMap()}.
 */
public class PatternLayoutBase_getInstanceConverterMap_9_STest {

    @Test
    public void testGetInstanceConverterMap() {
        // Create an anonymous concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide a minimal default map that contains at least the "d" key
                Map<String, String> defaults = new HashMap<>();
                defaults.put("d", "dummyDateConverter");
                return defaults;
            }
        };

        // First call – obtain the instance map
        Map<String, String> map1 = layout.getInstanceConverterMap();
        assertNotNull("The returned map must not be null", map1);

        // The map should be mutable – add a custom entry
        map1.put("customKey", "customValue");
        assertEquals("customValue", map1.get("customKey"));

        // Second call – obtain a fresh map instance
        Map<String, String> map2 = layout.getInstanceConverterMap();
        assertNotNull("The second returned map must not be null", map2);

        // The two maps must be different objects
        assertNotSame("Each call should return a new map instance", map1, map2);

        // The custom entry added to the first map must not appear in the second map
        assertNull("The second map must not contain entries added to the first map",
                map2.get("customKey"));

        // Verify that a known default converter key is present (e.g., "d" for date)
        assertTrue("The default converter map should contain the key 'd'",
                map2.containsKey("d"));
    }
}
