package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getInstanceConverterMap_9_SBTest {

    @Test
    public void testGetInstanceConverterMap() {
        // Create an anonymous concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }
        };

        // The map returned should never be null
        assertNotNull("instanceConverterMap should not be null", layout.getInstanceConverterMap());

        // Initially the map should be empty
        assertTrue("instanceConverterMap should be empty initially", layout.getInstanceConverterMap().isEmpty());

        // Add an entry and verify that the map reflects the change
        layout.getInstanceConverterMap().put("testKey", "testValue");
        assertEquals("testValue", layout.getInstanceConverterMap().get("testKey"));
        assertEquals("Map should contain exactly one entry", 1, layout.getInstanceConverterMap().size());
    }
}
