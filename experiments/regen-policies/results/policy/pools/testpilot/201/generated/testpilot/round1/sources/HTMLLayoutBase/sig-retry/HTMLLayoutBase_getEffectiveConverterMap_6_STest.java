package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#getEffectiveConverterMap()}.
 */
public class HTMLLayoutBase_getEffectiveConverterMap_6_STest {

    /**
     * Concrete subclass that supplies a minimal default converter map and
     * exposes a public method for adding user converters.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }

        /**
         * Provide a default map containing a dummy date‑converter so that the
         * test can verify the presence of the default entry.
         */
        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
            // The real HTMLLayoutBase uses a date converter keyed by "d" (or "date").
            // For the purpose of this test any supplier is sufficient.
            map.put("d", DummyConverter::new);
            return map;
        }

        /** Expose the protected {@code addConverter} method for the test. */
        public void registerConverter(String key, Class<? extends DynamicConverter<?>> converterClass) {
            super.addConverter(key, converterClass);
        }
    }

    /**
     * Verifies that the effective converter map is initialised, contains the default
     * converters and correctly reflects a user‑added converter.
     */
    @Test
    public void testGetEffectiveConverterMap() {
        // --------------------------------------------------------------------
        // 1. Create a concrete instance of the abstract HTMLLayoutBase.
        // --------------------------------------------------------------------
        TestHTMLLayout layout = new TestHTMLLayout();

        // Provide a mock Context – required for start() but not used otherwise.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.start(); // triggers initialisation of the converter map.

        // --------------------------------------------------------------------
        // 2. Retrieve the map and perform basic sanity checks.
        // --------------------------------------------------------------------
        Map<String, Supplier<DynamicConverter>> effectiveMap = layout.getEffectiveConverterMap();
        assertNotNull("Effective converter map must not be null", effectiveMap);
        assertFalse("Effective converter map must contain at least one entry", effectiveMap.isEmpty());

        // The HTML layout defines a date converter (key "d") by default.
        // We accept either the short key ("d") or the long key ("date") depending on
        // the Logback version.
        boolean hasDateKey = effectiveMap.containsKey("d") || effectiveMap.containsKey("date");
        assertTrue("Effective map should contain a date converter (key \"d\" or \"date\")", hasDateKey);

        // --------------------------------------------------------------------
        // 3. Add a custom converter and verify that it appears in the map.
        // --------------------------------------------------------------------
        layout.registerConverter("X", DummyConverter.class);

        Map<String, Supplier<DynamicConverter>> updatedMap = layout.getEffectiveConverterMap();
        assertTrue("Custom converter key \"X\" must be present after registration",
                updatedMap.containsKey("X"));

        // The supplier should create an instance of DummyConverter.
        DynamicConverter<?> supplied = updatedMap.get("X").get();
        assertThat("Supplier for key \"X\" must produce a DummyConverter instance",
                supplied, Matchers.instanceOf(DummyConverter.class));
    }

    /**
     * Simple {@link DynamicConverter} implementation used for the custom‑converter test.
     */
    public static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }
}
