package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBTest {

    /**
     * A minimal concrete subclass of {@link HTMLLayoutBase} that supplies a
     * deterministic default converter map and a trivial {@code doLayout}
     * implementation.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("key1", "default1");
            map.put("key2", "default2");
            return map;
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Verify merging of default map with a context‑provided map where the
        //    context map overrides a key from the default map and adds a new key.
        // --------------------------------------------------------------------
        TestHTMLLayout layout = new TestHTMLLayout();

        // Prepare a Context that holds a custom pattern rule registry.
        ContextBase context = new ContextBase();
        Map<String, String> contextMap = new HashMap<>();
        contextMap.put("key2", "context2"); // overrides default entry
        contextMap.put("key3", "context3"); // new entry
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, contextMap);
        layout.setContext(context);

        Map<String, String> effective = layout.getEffectiveConverterMap();

        // Expected size: default (2) + new entry (1) = 3
        assertEquals(3, effective.size());
        assertEquals("default1", effective.get("key1"));   // from default map
        assertEquals("context2", effective.get("key2"));   // overridden by context
        assertEquals("context3", effective.get("key3"));   // from context map

        // Ensure the returned map is a fresh copy (modifying it does not affect
        // the original default or context maps).
        effective.put("key4", "added");
        assertFalse(layout.getDefaultConverterMap().containsKey("key4"));
        assertFalse(contextMap.containsKey("key4"));

        // --------------------------------------------------------------------
        // 2. Verify behaviour when no context (or no registry) is present:
        //    only the default map should be returned.
        // --------------------------------------------------------------------
        layout.setContext(null);
        Map<String, String> onlyDefault = layout.getEffectiveConverterMap();

        assertEquals(2, onlyDefault.size());
        assertEquals("default1", onlyDefault.get("key1"));
        assertEquals("default2", onlyDefault.get("key2"));
        assertNull(onlyDefault.get("key3"));
    }
}
