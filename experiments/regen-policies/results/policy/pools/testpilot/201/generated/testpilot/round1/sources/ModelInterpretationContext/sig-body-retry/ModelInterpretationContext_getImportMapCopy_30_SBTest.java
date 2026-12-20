package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#getImportMapCopy()}.
 * The test verifies that the returned map is a shallow copy of the internal
 * import map – it contains the same entries but is a distinct object.
 */
public class ModelInterpretationContext_getImportMapCopy_30_SBTest {

    @Test
    public void testGetImportMapCopy() throws Exception {
        // Arrange: create a context and inject a known import map via reflection
        // ModelInterpretationContext requires a Logback Context instance.
        ContextBase ctx = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Build a sample import map
        Map<String, String> originalMap = new HashMap<>();
        originalMap.put("key1", "value1");
        originalMap.put("key2", "value2");

        // Use reflection to set the private 'importMap' field
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, originalMap);

        // Act: obtain a copy of the import map
        Map<String, String> copyMap = mic.getImportMapCopy();

        // Assert: the copy contains the same entries
        assertEquals("Copy should contain the same entries as the original", originalMap, copyMap);
        // Assert: the copy is a different instance
        assertNotSame("Copy should be a different object", originalMap, copyMap);

        // Modify the copy and ensure the original is unaffected
        copyMap.put("key3", "value3");
        assertFalse("Original map should not contain the newly added entry",
                originalMap.containsKey("key3"));
        assertTrue("Original map should still contain its original entries",
                originalMap.containsKey("key1") && originalMap.containsKey("key2"));
    }
}
