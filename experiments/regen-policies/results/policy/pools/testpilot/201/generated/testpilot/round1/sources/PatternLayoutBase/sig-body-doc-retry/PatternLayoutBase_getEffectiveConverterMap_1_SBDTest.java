package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBDTest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutBase} that allows us to
     * inject a default converter map and to add instance‑level converters.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** map that will be returned by {@link #getDefaultConverterMap()} */
        private final Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();

        /** expose the protected instance map for the test */
        void addInstanceConverter(String key, Supplier<DynamicConverter> supplier) {
            // instanceConverterMap is defined in the superclass as
            // Map<String, Supplier<DynamicConverter>>
            this.instanceConverterMap.put(key, supplier);
        }

        /** allow the test to set the default map */
        void putDefaultConverter(String key, Supplier<DynamicConverter> supplier) {
            defaultMap.put(key, supplier);
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterMap() {
            // Return the map we have populated in the test.
            return defaultMap;
        }

        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }
    }

    /** a trivial {@link DynamicConverter} implementation used only as a marker */
    private static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. Prepare default, context and instance converters -----------------
        TestPatternLayout layout = new TestPatternLayout();

        // default map contains "default" and "onlyDefault"
        Supplier<DynamicConverter> defaultSupplier = DummyConverter::new;
        Supplier<DynamicConverter> onlyDefaultSupplier = DummyConverter::new;
        layout.putDefaultConverter("default", defaultSupplier);
        layout.putDefaultConverter("onlyDefault", onlyDefaultSupplier);

        // context map contains "default" (should be overridden by instance later)
        // and "onlyContext"
        Supplier<DynamicConverter> contextSupplier = DummyConverter::new;
        Supplier<DynamicConverter> onlyContextSupplier = DummyConverter::new;
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("default", contextSupplier);
        contextMap.put("onlyContext", onlyContextSupplier);

        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS))
                .thenReturn(contextMap);
        layout.setContext(mockContext);

        // instance map contains "default" (most specific) and "onlyInstance"
        Supplier<DynamicConverter> instanceSupplier = DummyConverter::new;
        Supplier<DynamicConverter> onlyInstanceSupplier = DummyConverter::new;
        layout.addInstanceConverter("default", instanceSupplier);
        layout.addInstanceConverter("onlyInstance", onlyInstanceSupplier);

        // ----- 2. Invoke the method under test ------------------------------------
        Map<String, Supplier<DynamicConverter>> effectiveMap = layout.getEffectiveConverterMap();

        // ----- 3. Verify merging order and content --------------------------------
        // Expected keys: default, onlyDefault, onlyContext, onlyInstance
        assertEquals("Effective map should contain four distinct keys", 4, effectiveMap.size());

        // "default" must come from the instance map (most specific)
        assertSame("Instance supplier should win for key 'default'",
                instanceSupplier, effectiveMap.get("default"));

        // Keys that appear only in one source must be present unchanged
        assertSame("Only default supplier should be present",
                onlyDefaultSupplier, effectiveMap.get("onlyDefault"));
        assertSame("Only context supplier should be present",
                onlyContextSupplier, effectiveMap.get("onlyContext"));
        assertSame("Only instance supplier should be present",
                onlyInstanceSupplier, effectiveMap.get("onlyInstance"));
    }
}
