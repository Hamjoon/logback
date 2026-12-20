package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#getEffectiveConverterMap()}.
 */
public class PatternLayoutBase_getEffectiveConverterMap_1_STest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} required for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        private String pattern;

        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        /**
         * Provide a non‑empty default converter map so that the test can verify
         * that the default entries are present.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            // The IdentityConverter is part of logback‑core and guarantees the class exists.
            map.put("c", "ch.qos.logback.core.pattern.IdentityConverter");
            return map;
        }

        /**
         * Expose the protected {@code instanceConverterMap} field via a public setter
         * so the test can inject a custom map.
         */
        @Override
        public void setInstanceConverterMap(Map<String, String> instanceConverterMap) {
            this.instanceConverterMap = instanceConverterMap;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // Create a layout instance
        TestPatternLayout layout = new TestPatternLayout();

        // 1. Verify that the default effective map is non‑null and contains at least one entry
        Map<String, String> defaultMap = layout.getEffectiveConverterMap();
        assertNotNull("Default effective converter map should not be null", defaultMap);
        assertFalse("Default effective converter map should contain entries", defaultMap.isEmpty());

        // Capture the size of the default map for later comparison
        int defaultSize = defaultMap.size();

        // 2. Create a custom instance converter map that adds a new entry
        Map<String, String> customMap = new HashMap<>();
        customMap.put("X", "my.custom.Converter");

        // Apply the custom map to the layout
        layout.setInstanceConverterMap(customMap);

        // 3. Retrieve the effective map after setting the custom instance map
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // The effective map must contain the custom entry
        assertTrue("Effective map should contain the custom key 'X'",
                effectiveMap.containsKey("X"));
        assertEquals("my.custom.Converter", effectiveMap.get("X"));

        // The effective map must also contain all default entries (unless overridden)
        // Since we added a brand‑new key, the size should be defaultSize + 1
        assertEquals("Effective map size should be default size plus one for the custom entry",
                defaultSize + 1, effectiveMap.size());

        // Verify that a known default key (e.g., "c") is still present.
        // The exact default keys are implementation‑specific; we check that at least one
        // of the original keys is still present.
        boolean anyDefaultKeyPresent = false;
        for (String key : defaultMap.keySet()) {
            if (effectiveMap.containsKey(key)) {
                anyDefaultKeyPresent = true;
                break;
            }
        }
        assertTrue("Effective map should retain at least one of the original default keys",
                anyDefaultKeyPresent);
    }
}
