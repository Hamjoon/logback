package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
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
 * Test class for {@link PatternLayoutBase#getInstanceConverterMap()}.
 */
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
