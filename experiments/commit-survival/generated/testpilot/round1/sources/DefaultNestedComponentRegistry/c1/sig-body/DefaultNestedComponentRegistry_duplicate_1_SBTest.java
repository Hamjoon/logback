package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_duplicate_1_SBTest {

    @Test
    public void testDuplicate() throws Exception {
        // create two registries
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        // populate reg1
        putIntoMap(reg1, "defaultComponentMap", "CompA", String.class);
        putIntoMap(reg1, "tagToClassMap", "tagA", Integer.class);

        // populate reg2
        putIntoMap(reg2, "defaultComponentMap", "CompB", Double.class);
        putIntoMap(reg2, "tagToClassMap", "tagB", Long.class);

        // perform duplication
        reg1.duplicate(reg2);

        // retrieve internal maps via reflection
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> defaultMap = (Map<String, Class<?>>) getField(reg1, "defaultComponentMap");
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> tagMap = (Map<String, Class<?>>) getField(reg1, "tagToClassMap");

        // verify that reg1 now contains entries from both registries
        assertEquals("defaultComponentMap should contain two entries", 2, defaultMap.size());
        assertEquals(String.class, defaultMap.get("CompA"));
        assertEquals(Double.class, defaultMap.get("CompB"));

        assertEquals("tagToClassMap should contain two entries", 2, tagMap.size());
        assertEquals(Integer.class, tagMap.get("tagA"));
        assertEquals(Long.class, tagMap.get("tagB"));
    }

    // Helper to put a key/value pair into a private map field of the registry
    private static void putIntoMap(DefaultNestedComponentRegistry registry, String fieldName,
                                   String key, Class<?> value) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> map = (Map<String, Class<?>>) getField(registry, fieldName);
        map.put(key, value);
    }

    // Helper to obtain the value of a private field via reflection
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
