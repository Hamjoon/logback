package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getImport_31_SBDTest {

    @Test
    public void testGetImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to inject a known import mapping into the private importMap field
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);
        if (importMap == null) {
            importMap = new HashMap<>();
            importMapField.set(mic, importMap);
        }
        importMap.put("ch", "ch.qos.logback.core");
        importMap.put("log", "ch.qos.logback.core.log");

        // Act & Assert

        // 1. Null stem should return null
        assertNull("getImport(null) should return null", mic.getImport(null));

        // 2. Known stem should return the fully‑qualified class name from the map
        assertEquals("ch.qos.logback.core", mic.getImport("ch"));
        assertEquals("ch.qos.logback.core.log", mic.getImport("log"));

        // 3. Unknown stem should be returned unchanged
        String unknownStem = "unknownStem";
        assertEquals(unknownStem, mic.getImport(unknownStem));
    }
}
