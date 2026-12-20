package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBDTest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutBase} that allows us to
     * inject a custom default converter map.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        private final Map<String, String> defaultMap;

        TestPatternLayout(Map<String, String> defaultMap) {
            this.defaultMap = defaultMap;
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // make the visibility public to match the superclass declaration
            return defaultMap;
        }

        // The abstract method from LayoutBase must be implemented, but it is not used in this test.
        @Override
        public String doLayout(Object event) {
            return null;
        }

        /**
         * Helper that mimics the behaviour of {@code addConverter} used in the original test.
         * It directly manipulates the instance‑specific converter map.
         */
        public void addInstanceConverter(String key, String className) {
            // {@code instanceConverterMap} is protected in the superclass, so we can access it here.
            instanceConverterMap.put(key, className);
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. Prepare the default converter map -----
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("d", "defaultDate");
        defaultMap.put("p", "defaultLevel");

        // ----- 2. Prepare the context‑provided map -----
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("p", "contextLevel");   // should override default "p"
        contextMap.put("c", "contextClass");   // new entry

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        // ----- 3. Create the layout instance and configure it -----
        TestPatternLayout layout = new TestPatternLayout(defaultMap);
        layout.setContext(mockContext);

        // instance‑specific converters (most specific)
        layout.addInstanceConverter("c", "instanceClass"); // overrides context "c"
        layout.addInstanceConverter("m", "instanceMessage"); // new entry

        // ----- 4. Invoke the method under test -----
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // ----- 5. Verify the merging order and final content -----
        assertEquals("Effective map should contain exactly 4 entries", 4, effectiveMap.size());

        // default only
        assertEquals("defaultDate", effectiveMap.get("d"));

        // overridden by context
        assertEquals("contextLevel", effectiveMap.get("p"));

        // overridden by instance
        assertEquals("instanceClass", effectiveMap.get("c"));

        // added by instance
        assertEquals("instanceMessage", effectiveMap.get("m"));
    }
}
