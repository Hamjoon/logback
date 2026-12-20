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
     * (c) reflects converters added via {@code PatternLayoutBase.addConverter}.
     */
    @Test
    public void testGetInstanceConverterMap() {
        // --------------------------------------------------------------------
        // 1. Concrete subclass of the abstract PatternLayoutBase.
        // --------------------------------------------------------------------
        class MyPatternLayout extends PatternLayoutBase<Object> {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            /**
             * Provide the default converter map required by the abstract base class.
             * The map is the one maintained by {@link PatternLayoutBase}.
             */
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // The protected static field in the base class holds the defaults.
                return PatternLayoutBase.DEFAULT_CONVERTER_MAP;
            }
        }

        // --------------------------------------------------------------------
        // 2. Verify the initial (default‑only) map.
        // --------------------------------------------------------------------
        MyPatternLayout layout = new MyPatternLayout();
        layout.setContext(new ContextBase()); // required for full initialisation

        Map<String, String> initialMap = layout.getInstanceConverterMap();
        assertNotNull("The instance converter map must not be null", initialMap);

        // The key "c" (logger name) is part of Logback's default map.
        assertTrue("Default converter map should contain key \"c\"",
                initialMap.containsKey("c"));

        // --------------------------------------------------------------------
        // 3. Add a custom converter via the static method and verify it appears.
        // --------------------------------------------------------------------
        String customKey = "X";
        String customConverterClass = "java.lang.String"; // any class name works for the test
        PatternLayoutBase.addConverter(customKey, customConverterClass);

        // Create a fresh layout instance so that its instance map is built
        // after the custom converter has been registered.
        MyPatternLayout layoutAfterAdd = new MyPatternLayout();
        layoutAfterAdd.setContext(new ContextBase());

        Map<String, String> afterAddMap = layoutAfterAdd.getInstanceConverterMap();
        assertNotNull("Map after adding a converter must not be null", afterAddMap);
        assertTrue("Map should still contain the default key \"c\" after adding a custom converter",
                afterAddMap.containsKey("c"));
        assertTrue("Custom converter key must be present after addition", afterAddMap.containsKey(customKey));
        assertEquals("Custom converter class name must match the one added",
                customConverterClass, afterAddMap.get(customKey));
    }
}
