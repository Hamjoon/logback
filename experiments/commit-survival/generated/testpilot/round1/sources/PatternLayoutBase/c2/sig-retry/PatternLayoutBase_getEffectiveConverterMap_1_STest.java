package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_STest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutBase} that exposes the
     * protected {@code defaultConverterMap} and {@code instanceConverterMap}
     * fields so that we can set up test data.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** our own default map – we have to provide it because the base class
         *  declares {@code getDefaultConverterMap()} as abstract. */
        private final Map<String, String> myDefaultMap = new HashMap<>();

        TestPatternLayout() {
            // populate the default map via the overridden getter
            myDefaultMap.put("d", "date");
            myDefaultMap.put("x", "defaultX");

            // populate the instance map – this field is protected in the base class
            instanceConverterMap.put("p", "level");
            instanceConverterMap.put("x", "instanceX");
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return myDefaultMap;
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        TestPatternLayout layout = new TestPatternLayout();

        // First call – should merge default and instance maps
        Map<String, String> effectiveMap = layout.getEffectiveConverterMap();

        // Verify that all expected keys are present
        assertEquals("Map should contain exactly three entries", 3, effectiveMap.size());
        assertEquals("date", effectiveMap.get("d"));
        assertEquals("level", effectiveMap.get("p"));
        // Instance map overrides default map for key "x"
        assertEquals("instanceX", effectiveMap.get("x"));

        // Modify the returned map and ensure it does not affect the layout's internal state
        effectiveMap.put("newKey", "newValue");

        // A second call should return a map that does NOT contain the mutation above
        Map<String, String> effectiveMap2 = layout.getEffectiveConverterMap();
        assertFalse("The mutated key must not be present in a fresh effective map",
                effectiveMap2.containsKey("newKey"));
        // The original entries must still be correct
        assertEquals("date", effectiveMap2.get("d"));
        assertEquals("level", effectiveMap2.get("p"));
        assertEquals("instanceX", effectiveMap2.get("x"));
    }
}
