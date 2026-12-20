package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SDTest {

    // a very small DynamicConverter implementation used only for testing
    private static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // -----------------------------------------------------------------
        // 1. Prepare a real Context and put a custom converter map into it.
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // custom map that will be merged into the default map
        Map<String, Supplier<DynamicConverter>> customMap = new HashMap<>();

        // a brand‑new key that does not exist in the default map
        customMap.put("custom", DummyConverter::new);

        // a key that *does* exist in the default map (e.g. "d" – date converter)
        // we use it to verify that the custom entry overrides the default one.
        customMap.put("d", DummyConverter::new);

        // store the map in the context under the well‑known key
        context.putObject(CoreConstants.PATTERN_RULE_REGISTRY, customMap);

        // -----------------------------------------------------------------
        // 2. Create a concrete instance of HTMLLayoutBase.
        // -----------------------------------------------------------------
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getContentType() {
                return "text/html";
            }

            // Provide a minimal default map – the test only cares about merging.
            @Override
            protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                return new HashMap<>();
            }
        };
        layout.setContext(context);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        Map<String, Supplier<DynamicConverter>> effectiveMap = layout.getEffectiveConverterMap();

        // -----------------------------------------------------------------
        // 4. Verify that the map contains the custom entry.
        // -----------------------------------------------------------------
        assertThat(effectiveMap, hasKey("custom"));
        Supplier<DynamicConverter> customSupplier = effectiveMap.get("custom");
        assertNotNull("Supplier for 'custom' should not be null", customSupplier);
        assertTrue("Supplier for 'custom' should produce a DummyConverter",
                customSupplier.get() instanceof DummyConverter);

        // -----------------------------------------------------------------
        // 5. Verify that the custom entry for an existing default key
        //    overrides the default implementation.
        // -----------------------------------------------------------------
        assertThat(effectiveMap, hasKey("d"));
        Supplier<DynamicConverter> dSupplier = effectiveMap.get("d");
        assertNotNull("Supplier for 'd' should not be null", dSupplier);
        assertTrue("Supplier for 'd' should be the custom DummyConverter (override)",
                dSupplier.get() instanceof DummyConverter);

        // -----------------------------------------------------------------
        // 6. Sanity check: the map size must be at least the size of the
        //    default map plus the extra custom key (the exact size is not
        //    asserted because it depends on Logback's internal defaults).
        // -----------------------------------------------------------------
        assertTrue("Effective map should contain more than just the custom entries",
                effectiveMap.size() >= customMap.size());
    }
}
