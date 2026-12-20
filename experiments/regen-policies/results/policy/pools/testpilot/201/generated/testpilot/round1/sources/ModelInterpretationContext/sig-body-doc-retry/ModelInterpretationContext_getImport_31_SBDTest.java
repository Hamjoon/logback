package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getImport_31_SBDTest {

    @Test
    public void testGetImport() throws Exception {
        // Create a concrete Context implementation required by the constructor.
        Context context = new ContextBase();

        // Use the constructor that accepts a Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Use reflection to obtain the private importMap field and populate it.
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);
        if (importMap == null) {
            importMap = new HashMap<>();
            importMapField.set(mic, importMap);
        }
        importMap.put("myStem", "com.example.MyClass");

        // 1. Null input should return null.
        assertNull("getImport(null) should return null", mic.getImport(null));

        // 2. Unknown stem should be returned unchanged.
        String unknownStem = "unknownStem";
        assertEquals("Unknown stem should be returned unchanged",
                unknownStem, mic.getImport(unknownStem));

        // 3. Known stem should return the fully‑qualified class name from the map.
        assertEquals("Known stem should be resolved to its import",
                "com.example.MyClass", mic.getImport("myStem"));
    }
}
