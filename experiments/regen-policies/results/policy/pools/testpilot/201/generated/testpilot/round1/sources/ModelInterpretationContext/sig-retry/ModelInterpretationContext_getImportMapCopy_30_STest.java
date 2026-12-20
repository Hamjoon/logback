package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#getImportMapCopy()}.
 */
public class ModelInterpretationContext_getImportMapCopy_30_STest {

    @Test
    public void testGetImportMapCopy() throws Exception {
        // Create the context instance using a suitable constructor.
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Prepare a map with a known entry and inject it via reflection.
        Map<String, String> originalMap = new HashMap<>();
        originalMap.put("myKey", "myValue");

        // The field name used inside ModelInterpretationContext for the import map is "importMap".
        // If the implementation changes, this test will fail, which is acceptable because the
        // contract of getImportMapCopy() depends on that internal state.
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, originalMap);

        // Obtain a copy via the public API.
        Map<String, String> copyMap = mic.getImportMapCopy();

        // The copy must contain the same entries.
        assertEquals("Copy should contain the same entries as the original map", originalMap, copyMap);

        // The copy must be a different object (i.e., a true defensive copy).
        assertNotSame("Copy should be a different instance from the original map", originalMap, copyMap);

        // Mutating the copy must not affect the original map stored inside the context.
        copyMap.put("newKey", "newValue");
        assertEquals("Original map size should remain unchanged after mutating the copy",
                1, originalMap.size());
        assertFalse("Original map should not contain the newly added key",
                originalMap.containsKey("newKey"));
    }
}
