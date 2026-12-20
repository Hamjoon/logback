package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBTest {

    /**
     * A concrete subclass of {@link PatternLayoutBase} that supplies a default
     * converter map.  The generic type parameter is {@code Object} because the
     * layout does not actually format any event in this test.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> m = new HashMap<>();
            // default entry
            m.put("d", "defaultDate");
            m.put("c", "defaultClass");
            return m;
        }

        // The abstract method from LayoutBase must be implemented, but it is never used.
        @Override
        public String doLayout(Object event) {
            return null;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Prepare the layout instance with default, context and instance maps
        // --------------------------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();

        // ---- instance‑specific converters (most specific) -----------------
        Map<String, String> instanceMap = new HashMap<>();
        instanceMap.put("m", "instanceMessage");          // unique key
        instanceMap.put("d", "instanceDate");            // overrides default & context
        layout.setInstanceConverterMap(instanceMap);

        // ---- context‑level converters (middle specificity) -------------
        Context context = new ContextBase();
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("p", "contextPattern");               // unique key
        contextMap.put("d", "contextDate");                  // overrides default only
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(context);

        // --------------------------------------------------------------------
        // 2. Invoke the method under test
        // --------------------------------------------------------------------
        Map<String, String> effective = layout.getEffectiveConverterMap();

        // --------------------------------------------------------------------
        // 3. Verify that the map contains the merged entries with correct precedence
        // --------------------------------------------------------------------
        // All expected keys should be present
        assertTrue("Effective map should contain key from default map", effective.containsKey("c"));
        assertTrue("Effective map should contain key from context map", effective.containsKey("p"));
        assertTrue("Effective map should contain key from instance map", effective.containsKey("m"));
        assertTrue("Effective map should contain overridden key 'd'", effective.containsKey("d"));

        // Values from the most specific source must win
        assertEquals("instanceMessage", effective.get("m"));
        assertEquals("instanceDate", effective.get("d")); // instance overrides context & default

        // Values that are not overridden must be taken from their source
        assertEquals("defaultClass", effective.get("c")); // only in default map
        assertEquals("contextPattern", effective.get("p")); // only in context map
    }
}
