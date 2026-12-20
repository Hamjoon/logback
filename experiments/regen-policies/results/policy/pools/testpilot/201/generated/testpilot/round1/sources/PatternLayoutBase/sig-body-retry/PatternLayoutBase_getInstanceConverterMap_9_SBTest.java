package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class PatternLayoutBase_getInstanceConverterMap_9_SBTest {

    // Minimal concrete subclass of PatternLayoutBase to allow instantiation.
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the test does not depend on default converters.
            return new HashMap<>();
        }

        @Override
        public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            // Return an empty map – the test does not depend on default suppliers.
            return new HashMap<>();
        }
    }

    // Simple DynamicConverter implementation used for the supplier test.
    private static class DummyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dummy";
        }
    }

    @Test
    public void testGetInstanceConverterMap() {
        // Arrange: create a concrete PatternLayoutBase instance.
        TestPatternLayout layout = new TestPatternLayout();

        // Act: obtain the instance converter map.
        Map<String, Supplier<DynamicConverter>> map1 = layout.getInstanceConverterMap();

        // Assert: the map is non‑null and initially empty.
        assertNotNull("The instance converter map should not be null", map1);
        assertTrue("The instance converter map should be empty initially", map1.isEmpty());

        // Act: add a dummy supplier to the map.
        Supplier<DynamicConverter> dummySupplier = DummyConverter::new;
        map1.put("X", dummySupplier);

        // Assert: the same map reference is returned on subsequent calls.
        Map<String, Supplier<DynamicConverter>> map2 = layout.getInstanceConverterMap();
        assertSame("Subsequent calls should return the same map instance", map1, map2);

        // Assert: the entry is present and the supplier works as expected.
        assertTrue("Map should contain the key 'X' after insertion", map2.containsKey("X"));
        DynamicConverter converter = map2.get("X").get();
        assertNotNull("Supplier should produce a non‑null DynamicConverter", converter);
        assertTrue("Converter should be an instance of DummyConverter", converter instanceof DummyConverter);
        assertEquals("Converter should return the expected string", "dummy", converter.convert(null));
    }
}
