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
        // Arrange: create a context and set an initial property
        ContextBase ctx = new ContextBase();
        ctx.putProperty("key1", "value1");

        // Act: obtain a copy of the property map
        Map<String, String> copy1 = ctx.getCopyOfPropertyMap();

        // Assert: the copy contains the property that was set
        assertEquals("value1", copy1.get("key1"));
        assertEquals(1, copy1.size());

        // Mutate the copy and verify it does NOT affect the original context
        copy1.put("key2", "value2");
        assertNull("Original context must not see modifications made to the copy",
                ctx.getProperty("key2"));
        assertEquals("Original context property map size must remain unchanged",
                1, ctx.getCopyOfPropertyMap().size());

        // Add a new property to the context after the copy was taken
        ctx.putProperty("key3", "value3");

        // The first copy must not see the newly added property
        assertFalse("First copy must not contain newly added property",
                copy1.containsKey("key3"));

        // Obtain a fresh copy and verify it reflects the current state
        Map<String, String> copy2 = ctx.getCopyOfPropertyMap();
        assertEquals("value1", copy2.get("key1"));
        assertEquals("value3", copy2.get("key3"));
        assertEquals(2, copy2.size());
    }
}
