package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getEffectiveConverterMap_6_SBTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} that allows us to
     * inject a default converter map.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        private final Map<String, Supplier<DynamicConverter<Object>>> defaultMap;

        TestHTMLLayout(Map<String, Supplier<DynamicConverter<Object>>> defaultMap) {
            this.defaultMap = defaultMap;
        }

        @Override
        protected Map<String, Supplier<DynamicConverter<Object>>> getDefaultConverterSupplierMap() {
            return defaultMap;
        }

        // The abstract method from LayoutBase must be implemented, but it is never used in this test.
        @Override
        public String doLayout(Object event) {
            return null;
        }
    }

    /** Simple {@link DynamicConverter} implementation used for the test. */
    private static class DummyConverter extends DynamicConverter<Object> {
        private final String name;

        DummyConverter(String name) {
            this.name = name;
        }

        @Override
        public String convert(Object event) {
            return name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. Prepare default converter map -----
        Map<String, Supplier<DynamicConverter<Object>>> defaultMap = new HashMap<>();
        defaultMap.put("defaultKey", () -> new DummyConverter("default"));
        defaultMap.put("sharedKey", () -> new DummyConverter("defaultShared"));

        // ----- 2. Prepare context map (more specific) -----
        Map<String, Supplier<DynamicConverter<Object>>> contextMap = new HashMap<>();
        contextMap.put("contextKey", () -> new DummyConverter("context"));
        // This entry should override the one from the default map
        contextMap.put("sharedKey", () -> new DummyConverter("contextShared"));

        // ----- 3. Mock Context to return the context map -----
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS))
                .thenReturn(contextMap);

        // ----- 4. Create layout instance and inject the mocked context -----
        TestHTMLLayout layout = new TestHTMLLayout(defaultMap);
        layout.setContext(mockContext);

        // ----- 5. Invoke the method under test -----
        Map<String, Supplier<DynamicConverter<Object>>> effectiveMap = layout.getEffectiveConverterMap();

        // ----- 6. Verify the resulting map -----
        // It should contain all keys from both maps (default + context)
        assertThat(effectiveMap.keySet(), containsInAnyOrder("defaultKey", "contextKey", "sharedKey"));

        // Values for non‑overlapping keys must come from the original maps
        assertThat(effectiveMap.get("defaultKey").get().getName(), is("default"));
        assertThat(effectiveMap.get("contextKey").get().getName(), is("context"));

        // The overlapping key must be taken from the context map (more specific)
        assertThat(effectiveMap.get("sharedKey").get().getName(), is("contextShared"));
    }
}
