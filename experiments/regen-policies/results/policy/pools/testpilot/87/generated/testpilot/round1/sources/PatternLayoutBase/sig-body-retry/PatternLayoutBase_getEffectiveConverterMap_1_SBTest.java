package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBTest {

    /**
     * Verifies that {@link PatternLayoutBase#getEffectiveConverterMap()} merges the default,
     * context‑provided and instance‑specific converter maps in the correct order:
     * <ul>
     *   <li>default map is added first</li>
     *   <li>context map overrides default entries</li>
     *   <li>instance map overrides both</li>
     * </ul>
     */
    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Create a concrete PatternLayoutBase (the class is abstract)
        // --------------------------------------------------------------------
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual formatting needed for this test
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                Map<String, String> defaultMap = new HashMap<>();
                defaultMap.put("d", "DateConverter");          // default entry
                defaultMap.put("p", "LevelConverter");         // will be overridden by context
                return defaultMap;
            }
        };

        // --------------------------------------------------------------------
        // 2. Prepare a mock Context that returns a custom converter map
        // --------------------------------------------------------------------
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("p", "CustomLevelConverter"); // overrides default "p"
        contextMap.put("m", "MessageConverter");     // new entry from context

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);
        layout.setContext(mockContext);

        // --------------------------------------------------------------------
        // 3. Add instance‑specific converters (most specific)
        // --------------------------------------------------------------------
        // PatternLayoutBase does not expose a public addConverter method, but the
        // instance‑specific map can be accessed via getInstanceConverterMap().
        layout.getInstanceConverterMap().put("m", "InstanceMessageConverter"); // overrides context "m"
        layout.getInstanceConverterMap().put("x", "InstanceXConverter");       // new entry from instance

        // --------------------------------------------------------------------
        // 4. Invoke the method under test
        // --------------------------------------------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // --------------------------------------------------------------------
        // 5. Verify the merging order and final content
        // --------------------------------------------------------------------
        // Expected map after merging:
        // d -> DateConverter               (from default)
        // p -> CustomLevelConverter        (context overrides default)
        // m -> InstanceMessageConverter    (instance overrides context)
        // x -> InstanceXConverter          (instance only)
        assertEquals("Effective map should contain exactly 4 entries", 4, effectiveMap.size());

        assertEquals("DateConverter", effectiveMap.get("d"));
        assertEquals("CustomLevelConverter", effectiveMap.get("p"));
        assertEquals("InstanceMessageConverter", effectiveMap.get("m"));
        assertEquals("InstanceXConverter", effectiveMap.get("x"));
    }
}
