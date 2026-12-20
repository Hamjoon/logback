package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBDTest {

    /**
     * Concrete subclass of {@link PatternLayoutBase} that supplies a default converter map
     * and a trivial {@code doLayout} implementation.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("d", "date");   // default entry
            map.put("p", "level");  // will be overridden by context and instance maps
            return map;
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();

        // instance‑specific map (most specific)
        layout.instanceConverterMap.put("p", "instanceLevel"); // overrides context and default
        layout.instanceConverterMap.put("m", "msg");           // new entry

        // mock Context that supplies a map via the PATTERN_RULE_REGISTRY key
        Context mockContext = Mockito.mock(Context.class);
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("p", "customLevel"); // should be overridden by instance map
        contextMap.put("t", "thread");      // new entry from context
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);
        layout.setContext(mockContext);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // Expected composition:
        // - default map:  d->date, p->level
        // - context map overrides default: p->customLevel, adds t->thread
        // - instance map overrides both: p->instanceLevel, adds m->msg
        assertThat(effectiveMap, aMapWithSize(4));
        assertThat(effectiveMap, hasEntry("d", "date"));
        assertThat(effectiveMap, hasEntry("p", "instanceLevel"));
        assertThat(effectiveMap, hasEntry("t", "thread"));
        assertThat(effectiveMap, hasEntry("m", "msg"));
    }
}
