package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ModelInterpretationContext#getCopyOfPropertyMap()}.
 */
public class ModelInterpretationContext_getCopyOfPropertyMap_29_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a ModelInterpretationContext with a real Context and add a couple of properties.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.setProperty("key1", "value1");
        mic.setProperty("key2", "value2");

        // Act: obtain a copy of the internal property map.
        Map<String, String> copyMap = mic.getCopyOfPropertyMap();

        // Assert: the copy contains the same entries as the original.
        assertEquals(2, copyMap.size());
        assertEquals("value1", copyMap.get("key1"));
        assertEquals("value2", copyMap.get("key2"));

        // Assert: the returned map is a different instance (i.e., a true copy).
        assertNotSame(mic.getCopyOfPropertyMap(), copyMap);

        // Modify the copy and verify that the original context is unaffected.
        copyMap.remove("key1");
        assertTrue(copyMap.containsKey("key2"));
        assertFalse(copyMap.containsKey("key1"));

        // The original property map inside ModelInterpretationContext should still contain both entries.
        Map<String, String> originalMapAfterModification = mic.getCopyOfPropertyMap();
        assertEquals(2, originalMapAfterModification.size());
        assertEquals("value1", originalMapAfterModification.get("key1"));
        assertEquals("value2", originalMapAfterModification.get("key2"));
    }
}
