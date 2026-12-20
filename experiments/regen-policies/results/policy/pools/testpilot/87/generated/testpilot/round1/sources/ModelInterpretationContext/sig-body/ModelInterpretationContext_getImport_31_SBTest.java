package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_31_SBTest {

    @Test
    public void testGetImport() throws Exception {
        // Create a fresh ModelInterpretationContext (uses default constructor)
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Prepare a map that mimics the internal importMap
        Map<String, String> importMap = new HashMap<>();
        importMap.put("knownStem", "resolvedValue");

        // Inject the map into the private field 'importMap' via reflection
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, importMap);

        // 1. Null input should return null
        assertNull("getImport(null) should return null", mic.getImport(null));

        // 2. Stem not present in the map should be returned unchanged
        String unknownStem = "unknownStem";
        assertEquals("Stem not in importMap should be returned unchanged",
                unknownStem, mic.getImport(unknownStem));

        // 3. Stem present in the map should return the mapped value
        assertEquals("Stem present in importMap should be resolved to its value",
                "resolvedValue", mic.getImport("knownStem"));
    }
}
