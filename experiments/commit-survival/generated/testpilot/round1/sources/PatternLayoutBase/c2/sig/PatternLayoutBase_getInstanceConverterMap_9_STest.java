package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getInstanceConverterMap_9_STest {

    /**
     * Verify that {@link PatternLayoutBase#getInstanceConverterMap()} returns a map that
     * (a) is never {@code null},
     * (b) contains the default converters supplied by Logback, and
     * (c) reflects converters added via {@code addConverter}.
     */
    @Test
    public void testGetInstanceConverterMap() {
        // Create a concrete subclass of the abstract PatternLayoutBase.
        class MyPatternLayout extends PatternLayoutBase<Object> {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }
        }

        MyPatternLayout layout = new MyPatternLayout();
        // a Context is required for the layout to be fully initialised,
        // although the converter map does not depend on it.
        layout.setContext(new ContextBase());

        // 1. The map must be non‑null.
        Map<String, String> initialMap = layout.getInstanceConverterMap();
        assertNotNull("The instance converter map must not be null", initialMap);

        // 2. It must contain at least one known default converter.
        // The key "c" (logger name) is part of Logback's default map.
        assertTrue("Default converter map should contain key \"c\"",
                initialMap.containsKey("c"));

        // 3. Add a custom converter and verify that it appears in the map
        // together with the default entries.
        String customKey = "X";
        String customConverterClass = "java.lang.String"; // any class name is acceptable for the test
        layout.addConverter(customKey, customConverterClass);

        Map<String, String> afterAddMap = layout.getInstanceConverterMap();
        assertNotNull("Map after adding a converter must not be null", afterAddMap);
        assertTrue("Map should still contain the default key \"c\" after adding a custom converter",
                afterAddMap.containsKey("c"));
        assertTrue("Custom converter key must be present after addition", afterAddMap.containsKey(customKey));
        assertEquals("Custom converter class name must match the one added",
                customConverterClass, afterAddMap.get(customKey));
    }
}
