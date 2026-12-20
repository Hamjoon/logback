package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_getCopyOfPropertyMap_29_SBTest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a minimal Context (can be a mock) and a ModelInterpretationContext
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Populate the internal property map using the public API
        mic.addProperty("firstKey", "firstValue");
        mic.addProperty("secondKey", "secondValue");

        // Act: obtain a copy of the property map
        Map<String, String> copy1 = mic.getCopyOfPropertyMap();

        // Assert: the copy contains all expected entries
        assertEquals("Map should contain exactly 2 entries", 2, copy1.size());
        assertEquals("firstValue", copy1.get("firstKey"));
        assertEquals("secondValue", copy1.get("secondKey"));

        // Modify the returned copy and ensure it does NOT affect the internal map
        copy1.remove("firstKey");
        assertFalse("Modified copy should no longer contain 'firstKey'", copy1.containsKey("firstKey"));

        // Retrieve a fresh copy and verify the original data is intact
        Map<String, String> copy2 = mic.getCopyOfPropertyMap();
        assertTrue("Original map should still contain 'firstKey'", copy2.containsKey("firstKey"));
        assertEquals("firstValue", copy2.get("firstKey"));
        assertEquals("secondValue", copy2.get("secondKey"));
        assertEquals("Both copies should be equal in content", copy1, copy2);
    }
}
