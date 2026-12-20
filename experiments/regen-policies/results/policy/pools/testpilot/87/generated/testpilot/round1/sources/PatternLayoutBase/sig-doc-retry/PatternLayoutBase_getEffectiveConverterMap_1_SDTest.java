package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SDTest {

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} so that we can
     * instantiate it and manipulate the default converter map.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** our own mutable default‑converter map */
        private final Map<String, String> defaultConverterMap = new HashMap<>();

        TestPatternLayout() {
            // populate the default converter map with two entries.
            // one of them will be overridden by the context map.
            defaultConverterMap.put("foo", "com.example.FooDefaultConverter");
            defaultConverterMap.put("baz", "com.example.BazDefaultConverter");
        }

        /** expose the abstract contract required by {@link PatternLayoutBase} */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultConverterMap;
        }

        @Override
        public String getPattern() {
            return null;
        }

        @Override
        public void setPattern(String pattern) {
            // no‑op for this test
        }

        @Override
        public void start() {
            // No special start logic required for the test
            super.start();
        }

        /** make the effective map publicly accessible for the test */
        @Override
        public Map<String, String> getEffectiveConverterMap() {
            return super.getEffectiveConverterMap();
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // 1. Prepare a Context that contains a custom converter map.
        Context context = new ContextBase();
        Map<String, String> contextMap = new HashMap<>();
        // This entry is new and should be added to the effective map.
        contextMap.put("bar", "com.example.BarContextConverter");
        // This entry has the same key as a default entry and should override it.
        contextMap.put("foo", "com.example.FooContextConverter");
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);

        // 2. Create the layout and attach the context.
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(context);

        // 3. Invoke the method under test.
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // 4. Verify that the map contains the merged entries.
        //    - The overriding entry ("foo") must come from the context.
        assertEquals("com.example.FooContextConverter", effectiveMap.get("foo"));
        //    - The new entry ("bar") must be present.
        assertEquals("com.example.BarContextConverter", effectiveMap.get("bar"));
        //    - The untouched default entry ("baz") must still be present.
        assertEquals("com.example.BazDefaultConverter", effectiveMap.get("baz"));
        //    - The size should be exactly three (no extra entries).
        assertEquals(3, effectiveMap.size());
    }
}
