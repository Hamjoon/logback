package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBDTest {

    /**
     * A concrete subclass of {@link PatternLayoutBase} that supplies a default
     * converter map and a trivial {@code doLayout} implementation.  The generic
     * type parameter is {@code Object} because the layout does not depend on a
     * specific event type for this test.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** Required abstract method – not used in this test. */
        @Override
        public String doLayout(Object event) {
            return "";
        }

        /** Expose the protected instance‑converter map for the test. */
        public void addInstanceConverter(String key, String converterClass) {
            this.instanceConverterMap.put(key, converterClass);
        }

        /** The default map is {@code public} to match the visibility of the
         *  method in {@link PatternLayoutBase}. */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> m = new HashMap<>();
            m.put("d", "defaultDateConverter");
            m.put("p", "defaultLevelConverter");
            m.put("c", "defaultLoggerConverter");
            return m;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. prepare the layout instance ---------------------------------
        TestPatternLayout layout = new TestPatternLayout();

        // instance‑specific converters (most specific)
        layout.addInstanceConverter("p", "instanceLevelConverter");   // overrides context & default
        layout.addInstanceConverter("m", "instanceMessageConverter"); // new entry

        // ----- 2. prepare the context with a custom map (more specific than default) -----
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("d", "contextDateConverter");   // overrides default
        contextMap.put("p", "contextLevelConverter"); // will be overridden by instance map

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);
        layout.setContext(mockContext);

        // ----- 3. invoke the method under test ---------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // ----- 4. verify the merging order ------------------------------------
        // Expected entries:
        // - "d" from context (over default)
        // - "p" from instance (over context)
        // - "c" from default (no overrides)
        // - "m" from instance (new)
        assertEquals("Effective map should contain exactly 4 entries", 4, effectiveMap.size());
        assertEquals("contextDateConverter", effectiveMap.get("d"));
        assertEquals("instanceLevelConverter", effectiveMap.get("p"));
        assertEquals("defaultLoggerConverter", effectiveMap.get("c"));
        assertEquals("instanceMessageConverter", effectiveMap.get("m"));
    }
}
