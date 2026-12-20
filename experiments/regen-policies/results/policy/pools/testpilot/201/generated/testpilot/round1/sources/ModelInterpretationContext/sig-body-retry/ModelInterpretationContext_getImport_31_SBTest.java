package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getImport_31_SBTest {

    @Test
    public void testGetImport() {
        // Create a fresh interpretation context with a minimal Context implementation
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // 1. Null argument should return null
        assertNull("getImport(null) must return null", mic.getImport(null));

        // 2. Stem not present in the import map should be returned unchanged
        String unknownStem = "unknownStem";
        assertEquals("Stem not in map should be returned unchanged",
                unknownStem, mic.getImport(unknownStem));

        // 3. Add an import mapping and verify that the mapped value is returned
        String stem = "myStem";
        String mappedValue = "myMappedValue";
        mic.addImport(stem, mappedValue);
        assertEquals("Mapped value should be returned for known stem",
                mappedValue, mic.getImport(stem));

        // 4. Ensure that other stems are still returned unchanged
        String anotherStem = "anotherStem";
        assertEquals("Other stems should still be returned unchanged",
                anotherStem, mic.getImport(anotherStem));
    }
}
