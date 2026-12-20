package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutBase#getEffectiveConverterMap()}.
 */
public class PatternLayoutBase_getEffectiveConverterMap_1_SDTest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutBase} so that we can
     * instantiate it. The constructor populates the {@code defaultConverterMap}
     * with a couple of entries.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        TestPatternLayout() {
            // default converters
            defaultConverterMap.put("d", "ch.qos.logback.classic.pattern.DateConverter");
            defaultConverterMap.put("p", "ch.qos.logback.classic.pattern.LevelConverter");
        }

        @Override
        public String doLayout(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --- arrange ---------------------------------------------------------
        // 1. Create a concrete layout instance with a known default map.
        TestPatternLayout layout = new TestPatternLayout();

        // 2. Prepare a context‑provided map that overrides one default entry
        //    and adds a new one.
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("p", "my.custom.LevelConverter");   // overrides default "p"
        contextMap.put("c", "my.custom.LoggerConverter"); // new entry

        // 3. Mock a Context that returns the above map when asked for the
        //    PATTERN_RULE_REGISTRY object.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        // 4. Attach the mocked context to the layout.
        layout.setContext(mockContext);

        // --- act -------------------------------------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // --- assert ----------------------------------------------------------
        // The map should contain the default entry that was not overridden.
        assertEquals("ch.qos.logback.classic.pattern.DateConverter",
                     effectiveMap.get("d"));

        // The overridden entry should reflect the context's value.
        assertEquals("my.custom.LevelConverter",
                     effectiveMap.get("p"));

        // The new entry supplied by the context should be present.
        assertEquals("my.custom.LoggerConverter",
                     effectiveMap.get("c"));

        // No unexpected entries should be present.
        assertEquals(3, effectiveMap.size());
    }
}
