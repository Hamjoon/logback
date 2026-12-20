package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SimpleRuleStore_addPathPathMapping_2_STest {

    @Test
    public void testAddPathPathMapping() throws Exception {
        // Arrange: create a fresh SimpleRuleStore instance
        SimpleRuleStore store = new SimpleRuleStore();

        // Act: add a mapping and then a second mapping
        store.addPathPathMapping("original.path", "modified.path");
        store.addPathPathMapping("another.original", "another.modified");

        // Use reflection to obtain the private map that holds the mappings
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> pathMap = (Map<String, String>) mapField.get(store);

        // Assert: the map contains exactly the two entries we added
        assertEquals("Map should contain exactly two entries", 2, pathMap.size());
        assertEquals("modified.path", pathMap.get("original.path"));
        assertEquals("another.modified", pathMap.get("another.original"));

        // Verify that adding a mapping with the same original name overwrites the previous value
        store.addPathPathMapping("original.path", "new.modified");
        assertEquals("new.modified", pathMap.get("original.path"));
        assertEquals("Map should still contain two entries after overwrite", 2, pathMap.size());

        // Verify that illegal arguments are ignored (the method logs an error internally;
        // we just ensure the map is unchanged)
        store.addPathPathMapping(null, "shouldBeIgnored");
        store.addPathPathMapping("", "alsoIgnored");
        store.addPathPathMapping("valid.original", null);
        store.addPathPathMapping("valid.original", "");

        // The map should still contain only the three valid keys
        assertEquals("Map should still contain only three valid keys", 3, pathMap.size());
        assertTrue("Map should still contain key 'original.path'", pathMap.containsKey("original.path"));
        assertTrue("Map should still contain key 'another.original'", pathMap.containsKey("another.original"));
        assertTrue("Map should still contain key 'valid.original' (added earlier with null/empty ignored)", 
                   pathMap.containsKey("valid.original"));
    }
}
