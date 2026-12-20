package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_31_STest {

    @Test
    public void testGetImport() throws Exception {
        // 1. Create a proper Context and a fresh ModelInterpretationContext
        Context ctx = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // 2. When no import has been registered the result must be null
        assertNull("Import for an unknown stem should be null", mic.getImport("unknownStem"));

        // 3. Register an import. The API of ModelInterpretationContext does not guarantee
        //    the existence of a public addImport method, therefore we try to invoke it
        //    reflectively; if it does not exist we fall back to manipulating the internal map.
        final String stem = "myStem";
        final String value = "myValue";

        try {
            // Preferred: use a public addImport(String, String) if it exists
            Method addImport = ModelInterpretationContext.class.getMethod("addImport", String.class, String.class);
            addImport.invoke(mic, stem, value);
        } catch (NoSuchMethodException nsme) {
            // Fallback: directly populate the private import map (named "importMap" in the current Logback version)
            Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
            importMapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);
            importMap.put(stem, value);
        }

        // 4. The previously registered import must now be returned
        assertEquals("The value returned by getImport must match the one that was added",
                value, mic.getImport(stem));

        // 5. A different, non‑registered stem must still return null
        assertNull("Import for a non‑registered stem should be null", mic.getImport("otherStem"));
    }
}
