package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ContextBase#getCopyOfPropertyMap()}.
 */
public class ContextBase_getCopyOfPropertyMap_3_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a ContextBase and populate it with a few properties
        ContextBase context = new ContextBase();
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");

        // Act: obtain a copy of the internal property map
        Map<String, String> copy1 = context.getCopyOfPropertyMap();

        // Assert: the copy contains the expected entries
        assertEquals("Copy should contain exactly 2 entries", 2, copy1.size());
        assertEquals("value1", copy1.get("key1"));
        assertEquals("value2", copy1.get("key2"));

        // The copy must be a different object from any subsequent copy
        Map<String, String> copy2 = context.getCopyOfPropertyMap();
        assertNotSame("Each call should return a new map instance", copy1, copy2);

        // Mutate the first copy and verify that the original context is unaffected
        copy1.put("key3", "value3");
        copy1.remove("key1");

        // The context should still report the original values
        assertEquals("Original context must retain key1", "value1", context.getProperty("key1"));
        assertEquals("Original context must retain key2", "value2", context.getProperty("key2"));
        assertNull("Original context must not have key3", context.getProperty("key3"));

        // A fresh copy from the context should reflect the unchanged state
        Map<String, String> freshCopy = context.getCopyOfPropertyMap();
        assertEquals("Fresh copy should still contain 2 entries", 2, freshCopy.size());
        assertTrue("Fresh copy must contain key1", freshCopy.containsKey("key1"));
        assertTrue("Fresh copy must contain key2", freshCopy.containsKey("key2"));
        assertFalse("Fresh copy must not contain key3", freshCopy.containsKey("key3"));
    }
}
