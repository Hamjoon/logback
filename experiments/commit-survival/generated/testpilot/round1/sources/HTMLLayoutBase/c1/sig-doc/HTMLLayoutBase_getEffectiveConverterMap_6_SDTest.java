package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SDTest {

    /**
     * Concrete subclass of {@link HTMLLayoutBase} that exposes the protected
     * {@code defaultConverterMap} for test purposes.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        TestHTMLLayout() {
            // initialise a known default map entry
            defaultConverterMap.put("foo", "com.example.FooConverter");
        }

        @Override
        public String doLayout(Object event) {
            // not needed for this test
            return null;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // -----------------------------------------------------------------
        // 1. Verify merging of default map with a context‑provided map,
        //    including overriding of an existing key.
        // -----------------------------------------------------------------
        TestHTMLLayout layout = new TestHTMLLayout();

        // mock a Context that returns a map via the PATTERN_RULE_REGISTRY key
        Context ctx = Mockito.mock(Context.class);
        Map<String, String> ctxMap = new HashMap<>();
        ctxMap.put("bar", "com.example.BarConverter");                 // new entry
        ctxMap.put("foo", "com.example.OverrideFooConverter");        // overrides default
        Mockito.when(ctx.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(ctxMap);

        layout.setContext(ctx);
        Map<String, String> effective = layout.getEffectiveConverterMap();

        // the resulting map must contain both entries, with the overridden value
        assertEquals(2, effective.size());
        assertEquals("com.example.OverrideFooConverter", effective.get("foo"));
        assertEquals("com.example.BarConverter", effective.get("bar"));

        // -----------------------------------------------------------------
        // 2. Verify that when the context does not provide a map, the
        //    default map is returned unchanged.
        // -----------------------------------------------------------------
        TestHTMLLayout layoutNoCtx = new TestHTMLLayout();
        Context emptyCtx = Mockito.mock(Context.class);
        Mockito.when(emptyCtx.getObject(CoreConstants.PATTERN_RULE_REGISTRY)).thenReturn(null);
        layoutNoCtx.setContext(emptyCtx);

        Map<String, String> effectiveNoCtx = layoutNoCtx.getEffectiveConverterMap();

        assertEquals(1, effectiveNoCtx.size());
        assertEquals("com.example.FooConverter", effectiveNoCtx.get("foo"));
    }
}
