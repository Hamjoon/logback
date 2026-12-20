package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ContextBase_getCopyOfPropertyMap_3_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a ContextBase and populate it with a few properties
        ContextBase context = new ContextBase();
        context.putProperty("alpha", "A");
        context.putProperty("beta", "B");

        // Act: obtain a copy of the internal property map
        Map<String, String> firstCopy = context.getCopyOfPropertyMap();

        // Assert: the copy contains the expected entries
        assertEquals("Map should contain exactly 2 entries", 2, firstCopy.size());
        assertEquals("A", firstCopy.get("alpha"));
        assertEquals("B", firstCopy.get("beta"));

        // Modify the returned map
        firstCopy.put("gamma", "C");

        // The original context must remain unchanged
        assertNull("Original context must not have the new key", context.getProperty("gamma"));
        assertFalse("Second copy must not contain the added key",
                context.getCopyOfPropertyMap().containsKey("gamma"));

        // Obtain a second copy and verify it is a fresh instance and unchanged
        Map<String, String> secondCopy = context.getCopyOfPropertyMap();
        assertNotSame("Each call should return a new map instance", firstCopy, secondCopy);
        assertEquals("Second copy should still contain only the original entries", 2, secondCopy.size());
        assertEquals("A", secondCopy.get("alpha"));
        assertEquals("B", secondCopy.get("beta"));
    }
}
