package ch.qos.logback.core.pattern;

import ch.qos.logback.core.LayoutBase;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_STest {

    /**
     * Concrete subclass of {@link PatternLayoutBase} that allows us to
     * populate the protected {@code defaultConverterMap} and
     * {@code instanceConverterMap} fields.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** our own default map – we have to supply it because the base class
         *  makes the default map private and requires subclasses to implement
         *  {@code getDefaultConverterMap()} */
        private final Map<String, String> myDefaultMap = new HashMap<>();

        TestPatternLayout() {
            // default converters
            myDefaultMap.put("foo", "FooConverter");
            myDefaultMap.put("baz", "BazConverter");

            // instance‑specific converters (including an override for "foo")
            getInstanceConverterMap().put("foo", "FooOverride");
            getInstanceConverterMap().put("bar", "BarConverter");
        }

        /** required abstract method – simply returns the map we created above */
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

        // Obtain the effective map – it should be a fresh copy that merges defaults
        // with instance‑specific entries, letting the latter win on key collisions.
        Map<String, String> effective = layout.getEffectiveConverterMap();

        // ---- Content checks -------------------------------------------------
        // Expected keys: foo (overridden), baz (default only), bar (instance only)
        assertEquals("Effective map should contain exactly three entries", 3, effective.size());
        assertEquals("FooOverride", effective.get("foo"));
        assertEquals("BazConverter", effective.get("baz"));
        assertEquals("BarConverter", effective.get("bar"));

        // ---- Isolation checks ------------------------------------------------
        // Modifying the returned map must not affect the internal maps.
        effective.put("newKey", "NewValue");
        assertNull("Internal default map must not contain the newly added key",
                layout.getDefaultConverterMap().get("newKey"));
        assertNull("Internal instance map must not contain the newly added key",
                layout.getInstanceConverterMap().get("newKey"));

        // The original default entry for "foo" must remain unchanged.
        assertEquals("Default map must retain its original value for 'foo'",
                "FooConverter", layout.getDefaultConverterMap().get("foo"));
    }
}
