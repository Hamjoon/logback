package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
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

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getEffectiveConverterMap()}.
 */
public class HTMLLayoutBase_getEffectiveConverterMap_6_STest {

    @Test
    public void testGetEffectiveConverterMap() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not needed for this test
            }

            /**
             * Provide a minimal default converter map so that the abstract method is satisfied.
             * The real HTMLLayoutBase implementations normally return a map containing at least
             * the date ("d") and message ("m") converters.
             */
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                Map<String, String> defaults = new HashMap<>();
                defaults.put("d", "ch.qos.logback.core.pattern.DateConverter");
                defaults.put("m", "ch.qos.logback.core.pattern.MessageConverter");
                return defaults;
            }
        };

        // 1. Verify that the default effective map is non‑null and contains a known default key.
        Map<String, String> defaultMap = layout.getEffectiveConverterMap();
        assertNotNull("Default effective map should not be null", defaultMap);
        // The default map in HTMLLayoutBase always contains the date converter under key "d".
        assertTrue("Default map should contain the key \"d\"", defaultMap.containsKey("d"));

        // 2. Prepare a custom converter map that overrides an existing key and adds a new one.
        Map<String, String> customMap = new HashMap<>();
        customMap.put("d", "my.custom.DateConverter"); // override default
        customMap.put("x", "my.custom.XConverter");    // new entry

        // 3. Inject the custom map into the layout via reflection (the field is protected).
        Field converterMapField = HTMLLayoutBase.class.getDeclaredField("converterMap");
        converterMapField.setAccessible(true);
        converterMapField.set(layout, customMap);

        // 4. Retrieve the effective map again and verify merging/overriding behaviour.
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();
        assertNotNull("Effective map after injecting custom map should not be null", effectiveMap);

        // The custom entry must be present.
        assertEquals("Custom entry \"x\" should be present with its value",
                "my.custom.XConverter", effectiveMap.get("x"));

        // The overridden entry must reflect the custom value, not the default one.
        assertEquals("Key \"d\" should be overridden by the custom map",
                "my.custom.DateConverter", effectiveMap.get("d"));

        // The map should still contain other default entries (e.g., "m" for message).
        // We only assert that at least one other default key is still there.
        assertTrue("Effective map should still contain other default keys",
                effectiveMap.keySet().stream().anyMatch(k -> !"d".equals(k) && !"x".equals(k)));
    }
}
