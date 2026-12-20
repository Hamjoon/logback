package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.hamcrest.Matchers;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SBTest {

    @Test
    public void testGetEffectiveConverterMap() {
        // ----- 1. Mock Context with a context‑specific converter map -----
        Context mockContext = Mockito.mock(Context.class);
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        contextMap.put("key", () -> new TestConverter("context"));
        contextMap.put("contextOnly", () -> new TestConverter("contextOnly"));
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY_FOR_SUPPLIERS))
                .thenReturn(contextMap);

        // ----- 2. Create a concrete PatternLayoutBase implementation -----
        TestPatternLayout layout = new TestPatternLayout(mockContext);

        // ----- 3. Populate the instance‑specific converter map -----
        layout.addInstanceConverter("key", () -> new TestConverter("instance"));
        layout.addInstanceConverter("instanceOnly", () -> new TestConverter("instanceOnly"));

        // ----- 4. Invoke the method under test -----
        Map<String, Supplier<DynamicConverter>> effective = layout.getEffectiveConverterMap();

        // ----- 5. Verify the merged map respects precedence -----
        // Expected keys: defaultOnly, contextOnly, instanceOnly, key
        assertEquals(4, effective.size());
        assertThat(effective.keySet(),
                Matchers.containsInAnyOrder("defaultOnly", "contextOnly", "instanceOnly", "key"));

        // 'key' should come from the instance map (most specific)
        assertEquals("instance", ((TestConverter) effective.get("key").get()).getId());

        // Values from each source should be present unchanged
        assertEquals("defaultOnly", ((TestConverter) effective.get("defaultOnly").get()).getId());
        assertEquals("contextOnly", ((TestConverter) effective.get("contextOnly").get()).getId());
        assertEquals("instanceOnly", ((TestConverter) effective.get("instanceOnly").get()).getId());
    }

    // -----------------------------------------------------------------
    // Helper classes
    // -----------------------------------------------------------------

    /** Simple DynamicConverter that carries an identifier for testing. */
    static class TestConverter extends DynamicConverter<Object> {
        private final String id;

        TestConverter(String id) {
            this.id = id;
        }

        @Override
        public String convert(Object event) {
            return id;
        }

        public String getId() {
            return id;
        }
    }

    /** Concrete subclass of PatternLayoutBase exposing the protected map. */
    static class TestPatternLayout extends PatternLayoutBase<Object> {
        private final Context ctx;
        private String pattern; // required by abstract methods

        TestPatternLayout(Context ctx) {
            this.ctx = ctx;
        }

        /** Adds a converter to the instance‑specific map. */
        void addInstanceConverter(String key, Supplier<DynamicConverter> supplier) {
            // instanceConverterMap is protected in the superclass
            instanceConverterMap.put(key, supplier);
        }

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterMap() {
            Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
            map.put("key", () -> new TestConverter("default"));
            map.put("defaultOnly", () -> new TestConverter("defaultOnly"));
            return map;
        }

        @Override
        public Context getContext() {
            return ctx;
        }

        // -----------------------------------------------------------------
        // Required abstract members from PatternLayoutBase
        // -----------------------------------------------------------------
        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }
    }
}
