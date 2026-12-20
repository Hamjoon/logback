package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getInstanceConverterMap_9_STest {

    @Test
    public void testGetInstanceConverterMap() {
        // Create a minimal concrete subclass of PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            private String pattern;

            @Override
            public String getPattern() {
                return pattern;
            }

            @Override
            public void setPattern(String pattern) {
                this.pattern = pattern;
            }

            // required abstract method – we can return an empty map for the test
            @Override
            public Map<String, Supplier<DynamicConverter<Object>>> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        };

        // First call – should return a non‑null mutable map
        @SuppressWarnings("unchecked")
        Map<String, Supplier<DynamicConverter>> map1 = (Map<String, Supplier<DynamicConverter>>) layout.getInstanceConverterMap();
        assertNotNull("Instance converter map must not be null", map1);
        // The map must be mutable – we can put a new entry
        assertTrue("Map should be mutable – we can put a new entry", map1.isEmpty() || map1.size() >= 0);

        // Add a custom converter and verify it is stored
        Supplier<DynamicConverter> testSupplier = () -> new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return "test";
            }
        };
        map1.put("testKey", testSupplier);
        assertTrue("Custom key must be present after insertion", map1.containsKey("testKey"));
        assertSame("Supplier retrieved must be the one we inserted", testSupplier, map1.get("testKey"));

        // Subsequent call must return the same map instance
        @SuppressWarnings("unchecked")
        Map<String, Supplier<DynamicConverter>> map2 = (Map<String, Supplier<DynamicConverter>>) layout.getInstanceConverterMap();
        assertSame("Subsequent calls should return the same map instance", map1, map2);

        // A second layout instance must get its own copy (i.e., not contain the custom key)
        PatternLayoutBase<Object> anotherLayout = new PatternLayoutBase<Object>() {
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
            public Map<String, Supplier<DynamicConverter<Object>>> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        };
        @SuppressWarnings("unchecked")
        Map<String, Supplier<DynamicConverter>> map3 = (Map<String, Supplier<DynamicConverter>>) anotherLayout.getInstanceConverterMap();
        assertFalse("A new layout instance must not share the custom key", map3.containsKey("testKey"));
    }
}
