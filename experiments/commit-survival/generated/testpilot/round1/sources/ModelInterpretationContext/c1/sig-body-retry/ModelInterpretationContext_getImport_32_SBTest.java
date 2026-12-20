package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_SBTest {

    @Test
    public void testGetImport() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a ModelInterpretationContext instance.
        // The class does not expose a public API to manipulate the import
        // map, therefore we use reflection to inject a known map.
        // -----------------------------------------------------------------
        Context context = new ContextBase();                     // <-- provide required Context
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create a map with a single entry: "foo" -> "bar"
        Map<String, String> importMap = new HashMap<>();
        importMap.put("foo", "bar");

        // Inject the map into the private field 'importMap'
        java.lang.reflect.Field mapField = ModelInterpretationContext.class
                .getDeclaredField("importMap");
        mapField.setAccessible(true);
        mapField.set(mic, importMap);

        // -----------------------------------------------------------------
        // 1. Null argument should return null.
        // -----------------------------------------------------------------
        assertNull("getImport(null) must return null", mic.getImport(null));

        // -----------------------------------------------------------------
        // 2. Stem not present in the map should be returned unchanged.
        // -----------------------------------------------------------------
        String unknownStem = "baz";
        assertEquals("Stem not in import map must be returned unchanged",
                unknownStem, mic.getImport(unknownStem));

        // -----------------------------------------------------------------
        // 3. Stem present in the map should return the mapped value.
        // -----------------------------------------------------------------
        assertEquals("Stem present in import map must return its mapping",
                "bar", mic.getImport("foo"));
    }
}
