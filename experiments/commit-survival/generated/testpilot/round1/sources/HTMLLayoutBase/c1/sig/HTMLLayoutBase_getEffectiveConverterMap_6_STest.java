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

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getEffectiveConverterMap()}.
 */
public class HTMLLayoutBase_getEffectiveConverterMap_6_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it in the test. All abstract methods return empty strings – they
     * are not relevant for the behaviour under test.
     */
    private static class MinimalHTMLLayout extends HTMLLayoutBase<Object> {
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

        @Override
        public String getContentType() {
            return CoreConstants.CONTENT_TYPE_HTML;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Verify the default effective map contains a known default key.
        // --------------------------------------------------------------------
        MinimalHTMLLayout layout = new MinimalHTMLLayout();
        Map<String, String> defaultMap = layout.getEffectiveConverterMap();

        assertNotNull("Effective map must never be null", defaultMap);
        // The default map always contains the "date" conversion word.
        assertThat("Default map should contain the key 'date'",
                defaultMap.keySet(), Matchers.hasItem("date"));
        // The associated class name should look like a DateConverter.
        String dateConverter = defaultMap.get("date");
        assertNotNull("Converter class for 'date' must not be null", dateConverter);
        assertThat("Converter class for 'date' should contain 'DateConverter'",
                dateConverter, Matchers.containsString("DateConverter"));

        // --------------------------------------------------------------------
        // 2. Install a custom converter map and verify that it overrides defaults
        //    and that additional entries are present.
        // --------------------------------------------------------------------
        Map<String, String> customMap = new HashMap<>();
        customMap.put("date", "com.example.CustomDateConverter"); // overrides default
        customMap.put("myKey", "com.example.MyConverter");        // new entry
        layout.setConverterMap(customMap);

        Map<String, String> effectiveAfterCustom = layout.getEffectiveConverterMap();

        assertNotNull("Effective map after setting custom map must not be null", effectiveAfterCustom);
        // Overridden entry must reflect the custom value.
        assertEquals("Custom converter should override the default for 'date'",
                "com.example.CustomDateConverter", effectiveAfterCustom.get("date"));
        // New entry must be present.
        assertEquals("Custom entry 'myKey' must be present",
                "com.example.MyConverter", effectiveAfterCustom.get("myKey"));
        // A default entry that we did not override should still be present.
        // 'level' is a standard conversion word in Logback's default map.
        assertThat("Unchanged default key 'level' should still be present",
                effectiveAfterCustom.keySet(), Matchers.hasItem("level"));
    }
}
