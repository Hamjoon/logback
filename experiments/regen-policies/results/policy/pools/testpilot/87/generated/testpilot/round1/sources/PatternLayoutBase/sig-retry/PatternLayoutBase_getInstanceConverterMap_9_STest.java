package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getInstanceConverterMap_9_STest {

    @Test
    public void testGetInstanceConverterMap() {
        // Create a concrete instance of the abstract PatternLayoutBase.
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout needed for this test.
                return null;
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide a minimal default map that contains at least the "c" converter.
                Map<String, String> map = new HashMap<>();
                map.put("c", "ch.qos.logback.classic.pattern.LoggerConverter");
                return map;
            }
        };

        // The map should be non‑null.
        Map<String, String> map = layout.getInstanceConverterMap();
        assertNotNull("Instance converter map must not be null", map);

        // The map should contain at least one of the default converters (e.g., the logger name converter "c").
        assertTrue("Default converter key 'c' should be present", map.containsKey("c"));

        // Adding a custom entry must be reflected in the same map instance.
        String customKey = "custom";
        String customConverter = "my.package.CustomConverter";
        map.put(customKey, customConverter);
        assertEquals("Custom converter should be stored correctly",
                customConverter, layout.getInstanceConverterMap().get(customKey));

        // Subsequent calls must return the same map instance (no copying).
        assertSame("Subsequent calls should return the same map instance",
                map, layout.getInstanceConverterMap());
    }
}
