package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ContextBase#getCopyOfPropertyMap()}.
 */
public class ContextBase_getCopyOfPropertyMap_3_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a context and populate it with a couple of properties
        ContextBase context = new ContextBase();
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");

        // Act: obtain a copy of the internal property map
        Map<String, String> copy = context.getCopyOfPropertyMap();

        // Assert: the copy contains the same entries as the original
        assertEquals("Copy should contain exactly 2 entries", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // Modify the copy and verify that the original context is unaffected
        copy.put("key3", "value3");
        copy.remove("key1");

        // The context should still have the original values
        assertEquals("Original context must still contain key1", "value1", context.getProperty("key1"));
        assertNull("Original context must not contain key3", context.getProperty("key3"));

        // A fresh copy should reflect the unchanged state of the context
        Map<String, String> freshCopy = context.getCopyOfPropertyMap();
        assertEquals("Fresh copy should still contain 2 entries", 2, freshCopy.size());
        assertTrue("Fresh copy must contain key1", freshCopy.containsKey("key1"));
        assertTrue("Fresh copy must contain key2", freshCopy.containsKey("key2"));
        assertFalse("Fresh copy must not contain key3", freshCopy.containsKey("key3"));

        // Ensure that each call returns a new map instance
        assertNotSame("Each call should return a new map instance", copy, freshCopy);
    }
}
