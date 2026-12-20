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
        // Arrange: create a ContextBase and set some properties
        ContextBase context = new ContextBase();
        context.putProperty("key1", "value1");
        context.putProperty("key2", "value2");

        // Act: obtain a copy of the property map
        Map<String, String> copy1 = context.getCopyOfPropertyMap();

        // Assert: the copy contains the current entries
        assertEquals("value1", copy1.get("key1"));
        assertEquals("value2", copy1.get("key2"));
        assertEquals(2, copy1.size());

        // Modify the returned copy
        copy1.put("key1", "newValue1");
        copy1.put("key3", "value3");

        // The original context must remain unchanged
        assertEquals("value1", context.getProperty("key1"));
        assertNull(context.getProperty("key3"));
        assertEquals("value2", context.getProperty("key2"));

        // Obtain a second snapshot after the original context is unchanged
        Map<String, String> copy2 = context.getCopyOfPropertyMap();

        // The second copy must reflect the original context, not the modifications made to copy1
        assertEquals("value1", copy2.get("key1"));
        assertEquals("value2", copy2.get("key2"));
        assertFalse(copy2.containsKey("key3"));
        assertEquals(2, copy2.size());

        // Add a new property to the context after the first copy was taken
        context.putProperty("key4", "value4");

        // The first copy must not see the new property (snapshot semantics)
        assertFalse(copy1.containsKey("key4"));
        // The second copy, taken before the new property, also must not see it
        assertFalse(copy2.containsKey("key4"));
        // A fresh copy must see the new property
        Map<String, String> copy3 = context.getCopyOfPropertyMap();
        assertEquals("value4", copy3.get("key4"));
        assertEquals(3, copy3.size());
    }
}
