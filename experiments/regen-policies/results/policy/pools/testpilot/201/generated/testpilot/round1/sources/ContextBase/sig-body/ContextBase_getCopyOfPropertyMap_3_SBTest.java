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
        // Arrange: create a context and populate it with a few properties
        ContextBase context = new ContextBase();
        context.putProperty("alpha", "A");
        context.putProperty("beta", "B");

        // Act: obtain a copy of the internal property map
        Map<String, String> copy1 = context.getCopyOfPropertyMap();

        // Assert: the copy reflects the current state
        assertEquals("Copy should contain exactly two entries", 2, copy1.size());
        assertEquals("A", copy1.get("alpha"));
        assertEquals("B", copy1.get("beta"));

        // Assert: the returned map is a different instance (i.e., a true copy)
        assertNotSame("Returned map must be a new instance", copy1, context.getCopyOfPropertyMap());

        // Modify the copy and verify that the context's internal map is unchanged
        copy1.put("alpha", "Modified");
        copy1.remove("beta");
        copy1.put("gamma", "G");

        // The context should still return the original values
        assertEquals("A", context.getProperty("alpha"));
        assertEquals("B", context.getProperty("beta"));
        assertNull("Context should not have a 'gamma' property", context.getProperty("gamma"));

        // Obtain a second copy after mutating the context to ensure snapshot behaviour
        context.putProperty("delta", "D");
        Map<String, String> copy2 = context.getCopyOfPropertyMap();

        // The new copy should contain the newly added property, but not the changes made to the first copy
        assertEquals("Copy should now contain three entries", 3, copy2.size());
        assertEquals("A", copy2.get("alpha"));
        assertEquals("B", copy2.get("beta"));
        assertEquals("D", copy2.get("delta"));
        assertNull("Copy should not contain 'gamma' which was only added to the first copy", copy2.get("gamma"));
    }
}
