package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PatternLayoutBase_getEffectiveConverterMap_1_SDTest {

    /**
     * Dummy converter used for the default map.
     */
    public static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "default";
        }
    }

    /**
     * Dummy converter used for the context‑provided map.
     */
    public static class DummyConverter2 extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "context";
        }
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} so that we can
     * instantiate it in the test.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        /** a mutable map that will act as the default converter registry */
        private final Map<String, Supplier<DynamicConverter>> defaultMap = new HashMap<>();

        @Override
        protected Map<String, Supplier<DynamicConverter>> getDefaultConverterMap() {
            return defaultMap;
        }

        @Override
        public String doLayout(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testGetEffectiveConverterMap() {
        // 1. Create a layout and register a default converter under the key "foo".
        TestPatternLayout layout = new TestPatternLayout();
        layout.getDefaultConverterMap().put("foo", DummyConverter::new); // default entry

        // 2. Prepare a context map that:
        //    – overrides "foo" with a different converter,
        //    – adds a brand‑new entry "bar".
        Map<String, Supplier<DynamicConverter>> contextMap = new HashMap<>();
        // Override entry: use a ConverterSupplierByClassName that will create DummyConverter2
        contextMap.put("foo", new ConverterSupplierByClassName("foo", DummyConverter2.class.getName()));
        // New entry
        contextMap.put("bar", new ConverterSupplierByClassName("bar", DummyConverter2.class.getName()));

        // 3. Mock a Context that returns the above map when asked for the rule registry.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getObject(CoreConstants.PATTERN_RULE_REGISTRY))
               .thenReturn(contextMap);
        layout.setContext(mockContext);

        // 4. Invoke the method under test.
        Map<String, Supplier<DynamicConverter>> effectiveMap = layout.getEffectiveConverterMap();

        // 5. Verify that the map contains both keys.
        assertThat(effectiveMap.keySet(), containsInAnyOrder("foo", "bar"));
        assertEquals(2, effectiveMap.size());

        // 6. Verify that the "foo" entry comes from the context (i.e. it is a
        //    ConverterSupplierByClassName, not the default supplier that was added
        //    via the default map).
        Supplier<DynamicConverter> fooSupplier = effectiveMap.get("foo");
        assertTrue(fooSupplier instanceof ConverterSupplierByClassName);
        // The supplier should create an instance of DummyConverter2.
        DynamicConverter<?> fooConverter = fooSupplier.get();
        assertTrue(fooConverter instanceof DummyConverter2);

        // 7. Verify that the "bar" entry is present and also supplied by the context.
        Supplier<DynamicConverter> barSupplier = effectiveMap.get("bar");
        assertNotNull(barSupplier);
        assertTrue(barSupplier instanceof ConverterSupplierByClassName);
        DynamicConverter<?> barConverter = barSupplier.get();
        assertTrue(barConverter instanceof DummyConverter2);
    }
}
