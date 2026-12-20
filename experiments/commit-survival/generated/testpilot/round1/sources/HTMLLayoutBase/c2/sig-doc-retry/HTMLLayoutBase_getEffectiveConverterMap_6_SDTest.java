package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SDTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     * All abstract methods are implemented with simple stubs.  The default converter
     * map contains a single entry so that the test can reliably pick a key to
     * override.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        /**
         * Provide a non‑empty default converter map.  The concrete value does not
         * matter for the test – it only needs to contain at least one entry.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("defaultKey", "com.example.DefaultConverter");
            return map;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Obtain the default effective converter map (no custom map in context)
        // --------------------------------------------------------------------
        ContextBase context = new ContextBase();

        TestHTMLLayout defaultLayout = new TestHTMLLayout();
        defaultLayout.setContext(context);
        defaultLayout.start();                     // triggers map creation
        Map<String, String> defaultMap = defaultLayout.getEffectiveConverterMap();

        assertNotNull("Default map must not be null", defaultMap);
        assertFalse("Default map should contain at least one entry", defaultMap.isEmpty());

        // --------------------------------------------------------------------
        // 2. Prepare a custom converter map and put it into the context
        // --------------------------------------------------------------------
        Map<String, String> customMap = new HashMap<>();
        customMap.put("customKey", "com.example.CustomConverter");

        // Choose a key that is guaranteed to exist in the default map and
        // override its value to verify that the custom map wins.
        Iterator<String> it = defaultMap.keySet().iterator();
        assertTrue("Default map must have a key to override", it.hasNext());
        String overriddenKey = it.next();
        customMap.put(overriddenKey, "com.example.OverrideConverter");

        // Store the custom map under the key expected by HTMLLayoutBase
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, customMap);

        // --------------------------------------------------------------------
        // 3. Create a new layout instance that will see the custom map
        // --------------------------------------------------------------------
        TestHTMLLayout customLayout = new TestHTMLLayout();
        customLayout.setContext(context);
        customLayout.start();                      // recompute effective map
        Map<String, String> mergedMap = customLayout.getEffectiveConverterMap();

        // --------------------------------------------------------------------
        // 4. Assertions – merged map must contain both default and custom entries,
        //    and custom entries must override defaults when keys clash.
        // --------------------------------------------------------------------
        assertNotNull("Merged map must not be null", mergedMap);
        // custom entry present
        assertThat("Merged map should contain the custom key",
                mergedMap, hasKey("customKey"));
        assertEquals("com.example.CustomConverter",
                mergedMap.get("customKey"));

        // overridden entry present and takes the custom value
        assertEquals("com.example.OverrideConverter",
                mergedMap.get(overriddenKey));

        // size must be at least as large as the default map (could be equal if
        // the only added entry overwrote an existing one)
        assertTrue("Merged map size should be >= default map size",
                mergedMap.size() >= defaultMap.size());
    }
}
