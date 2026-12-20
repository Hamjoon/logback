package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link DefaultNestedComponentRegistry#duplicate(DefaultNestedComponentRegistry)}.
 */
public class DefaultNestedComponentRegistry_duplicate_1_SBTest {

    @SuppressWarnings("unchecked")
    private Map<String, Object> getMap(DefaultNestedComponentRegistry registry, String fieldName) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return (Map<String, Object>) f.get(registry);
    }

    @Test
    public void testDuplicate() throws Exception {
        // Create two registries
        DefaultNestedComponentRegistry registry1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = new DefaultNestedComponentRegistry();

        // Populate registry1
        Map<String, Object> defaultMap1 = getMap(registry1, "defaultComponentMap");
        Map<String, Object> tagMap1 = getMap(registry1, "tagToClassMap");
        defaultMap1.put("tag1", "class1");
        tagMap1.put("tagA", String.class);

        // Populate registry2
        Map<String, Object> defaultMap2 = getMap(registry2, "defaultComponentMap");
        Map<String, Object> tagMap2 = getMap(registry2, "tagToClassMap");
        defaultMap2.put("tag2", "class2");
        tagMap2.put("tagB", Integer.class);

        // Verify initial state
        assertEquals(1, defaultMap1.size());
        assertEquals(1, tagMap1.size());
        assertEquals(1, defaultMap2.size());
        assertEquals(1, tagMap2.size());

        // Perform duplicate: registry1 should absorb entries from registry2
        registry1.duplicate(registry2);

        // After duplication, registry1 should contain entries from both registries
        assertEquals(2, defaultMap1.size());
        assertTrue(defaultMap1.containsKey("tag1"));
        assertTrue(defaultMap1.containsKey("tag2"));
        assertEquals("class1", defaultMap1.get("tag1"));
        assertEquals("class2", defaultMap1.get("tag2"));

        assertEquals(2, tagMap1.size());
        assertTrue(tagMap1.containsKey("tagA"));
        assertTrue(tagMap1.containsKey("tagB"));
        assertEquals(String.class, tagMap1.get("tagA"));
        assertEquals(Integer.class, tagMap1.get("tagB"));

        // registry2 must remain unchanged
        assertEquals(1, defaultMap2.size());
        assertTrue(defaultMap2.containsKey("tag2"));
        assertEquals("class2", defaultMap2.get("tag2"));

        assertEquals(1, tagMap2.size());
        assertTrue(tagMap2.containsKey("tagB"));
        assertEquals(Integer.class, tagMap2.get("tagB"));
    }
}
