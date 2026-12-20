package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBTest {

    /**
     * A concrete subclass of {@link PatternLayoutBase} that allows us to
     * control the default converter map.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        private final Map<String, String> defaultMap;

        TestPatternLayout(Map<String, String> defaultMap) {
            this.defaultMap = defaultMap;
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        // Minimal implementation required by the abstract superclass.
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. default map (least specific) -----
        Map<String, String> defaultMap = new HashMap<>();
        defaultMap.put("A", "DefaultA");
        defaultMap.put("B", "DefaultB");

        // ----- 2. context map (more specific) -----
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("B", "ContextB");   // overrides default B
        contextMap.put("C", "ContextC");

        // Mock a Context that returns the contextMap for the PATTERN_RULE_REGISTRY key
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        // ----- 3. instance map (most specific) -----
        TestPatternLayout layout = new TestPatternLayout(defaultMap);
        layout.setContext(mockContext);
        // Directly manipulate the instance converter map
        layout.getInstanceConverterMap().put("C", "InstanceC"); // overrides context C
        layout.getInstanceConverterMap().put("D", "InstanceD"); // new entry

        // ----- 4. invoke the method under test -----
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // ----- 5. verify the merging order and final content -----
        // Expected map after merging:
        // A -> DefaultA (only in default)
        // B -> ContextB (default overridden by context)
        // C -> InstanceC (context overridden by instance)
        // D -> InstanceD (only in instance)
        assertEquals("Effective map should contain exactly 4 entries", 4, effectiveMap.size());

        assertThat(effectiveMap, hasEntry("A", "DefaultA"));
        assertThat(effectiveMap, hasEntry("B", "ContextB"));
        assertThat(effectiveMap, hasEntry("C", "InstanceC"));
        assertThat(effectiveMap, hasEntry("D", "InstanceD"));
    }
}
