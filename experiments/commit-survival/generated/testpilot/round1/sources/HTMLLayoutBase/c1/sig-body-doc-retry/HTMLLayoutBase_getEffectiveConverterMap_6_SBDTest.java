package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBDTest {

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. Layout with a default map and a context map (context overrides) -----
        // Create a concrete instance of HTMLLayoutBase by providing a minimal subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                Map<String, String> m = new HashMap<>();
                m.put("a", "defaultA");
                m.put("b", "defaultB");
                return m;
            }

            @Override
            public String doLayout(Object event) {
                // Minimal implementation – not used in this test.
                return "";
            }
        };

        // Mock a Context that returns a map via the PATTERN_RULE_REGISTRY key.
        @SuppressWarnings("unchecked")
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "contextB"); // should override default entry for "b"
        contextMap.put("c", "contextC"); // new entry

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        layout.setContext(mockContext);

        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // Verify that the map contains the merged entries with the correct precedence.
        assertEquals("Effective map should contain three keys", 3, effectiveMap.size());
        assertEquals("default entry for 'a' must be present", "defaultA", effectiveMap.get("a"));
        assertEquals("context entry for 'b' must override default", "contextB", effectiveMap.get("b"));
        assertEquals("context entry for 'c' must be present", "contextC", effectiveMap.get("c"));

        // ----- 2. Layout without a context (only default map should be returned) -----
        HTMLLayoutBase<Object> layoutNoContext = new HTMLLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                Map<String, String> m = new HashMap<>();
                m.put("x", "defaultX");
                return m;
            }

            @Override
            public String doLayout(Object event) {
                // Minimal implementation – not used in this test.
                return "";
            }
        };
        // Do NOT set a context – leave it null.
        Map<String, String> effectiveMapNoContext = layoutNoContext.getEffectiveConverterMap();

        assertEquals("Only the default map should be returned when context is null",
                     1, effectiveMapNoContext.size());
        assertEquals("default entry for 'x' must be present", "defaultX", effectiveMapNoContext.get("x"));
    }
}
