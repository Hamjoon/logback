package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SDTest {

    /**
     * Concrete subclass of {@link PatternLayoutBase} needed for instantiation.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** Holds the default converter map for the test. */
        private final Map<String, String> defaultMap = new HashMap<>();

        @Override
        public String doLayout(Object event) {
            return null; // not used in this test
        }

        /** Provide the default converter map required by {@link PatternLayoutBase}. */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return defaultMap;
        }

        /** Expose the default map for test setup. */
        Map<String, String> getDefaultMap() {
            return defaultMap;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // -----------------------------------------------------------------
        // Arrange – create a layout with a known default converter map
        // -----------------------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();
        Map<String, String> defaultMap = layout.getDefaultMap();
        defaultMap.put("d", "date");          // default entry
        defaultMap.put("c", "logger");        // another default entry

        // -----------------------------------------------------------------
        // Arrange – mock a Context that supplies an additional map
        // -----------------------------------------------------------------
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("p", "level");          // new entry supplied by context
        contextMap.put("d", "customDate");    // overrides default entry "d"

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        layout.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act – obtain the effective converter map
        // -----------------------------------------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // -----------------------------------------------------------------
        // Assert – the map contains merged entries and respects overrides
        // -----------------------------------------------------------------
        // default entries that are not overridden must be present
        assertThat(effectiveMap, hasEntry("c", "logger"));
        // entry supplied by the context must be present
        assertThat(effectiveMap, hasEntry("p", "level"));
        // overridden entry must reflect the context's value, not the default
        assertThat(effectiveMap, hasEntry("d", "customDate"));
        // total size should be 3 (c, p, d)
        assertThat(effectiveMap.keySet(), hasSize(3));
    }
}
