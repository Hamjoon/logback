package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getEffectiveConverterMap()}.
 */
public class HTMLLayoutBase_getEffectiveConverterMap_6_SBTest {

    /**
     * Concrete subclass that supplies a deterministic default converter map.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("a", "defaultA");
            map.put("b", "defaultB");
            return map;
        }

        // The abstract start/stop methods are not used in this test.
        @Override
        public void start() { }

        @Override
        public void stop() { }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Verify merging of default map with a non‑null context map.
        // --------------------------------------------------------------------
        TestHTMLLayout layout = new TestHTMLLayout();

        // Mock a Context that returns a custom pattern‑rule registry map.
        Context mockContext = Mockito.mock(Context.class);
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("b", "contextB"); // should override default entry for "b"
        contextMap.put("c", "contextC"); // new entry not present in default map
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);

        layout.setContext(mockContext);

        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // Expected map: a from default, b overridden, c from context.
        assertEquals("Effective map should contain three entries", 3, effectiveMap.size());
        assertEquals("defaultA", effectiveMap.get("a"));
        assertEquals("contextB", effectiveMap.get("b"));
        assertEquals("contextC", effectiveMap.get("c"));

        // --------------------------------------------------------------------
        // 2. Verify that when the context is null, only the default map is used.
        // --------------------------------------------------------------------
        layout.setContext(null);
        Map<String, String> effectiveMapNoContext = layout.getEffectiveConverterMap();

        assertEquals("Effective map without context should contain two entries", 2, effectiveMapNoContext.size());
        assertEquals("defaultA", effectiveMapNoContext.get("a"));
        assertEquals("defaultB", effectiveMapNoContext.get("b"));
        assertNull("Key 'c' should not be present when context is null", effectiveMapNoContext.get("c"));
    }
}
