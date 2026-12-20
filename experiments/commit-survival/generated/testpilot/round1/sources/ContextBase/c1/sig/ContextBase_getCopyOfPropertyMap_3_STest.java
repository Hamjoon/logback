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
        // Arrange: create a context and populate it with a few properties
        ContextBase context = new ContextBase();
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");

        // Act: obtain a copy of the internal property map
        Map<String, String> copy = context.getCopyOfPropertyMap();

        // Assert: the copy contains the expected entries
        assertEquals("Copy should contain exactly two entries", 2, copy.size());
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));

        // Assert: the returned map is a distinct object (modifying it must not affect the context)
        assertNotSame("Returned map must be a new instance", copy, context.getCopyOfPropertyMap());

        // Modify the copy
        copy.put("key3", "value3");

        // The original context must remain unchanged
        assertNull("Context must not contain the newly added key", context.getProperty("key3"));
        Map<String, String> copyAfterModification = context.getCopyOfPropertyMap();
        assertEquals("Context's property map size must remain unchanged", 2, copyAfterModification.size());
        assertFalse("Modified copy must not affect the context's map",
                copyAfterModification.containsKey("key3"));
    }
}
