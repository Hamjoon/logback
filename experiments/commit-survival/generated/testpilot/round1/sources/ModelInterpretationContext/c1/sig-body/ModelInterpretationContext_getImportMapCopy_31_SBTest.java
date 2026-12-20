package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getImportMapCopy_31_SBTest {

    @Test
    public void testGetImportMapCopy() throws Exception {
        // Arrange: create a fresh context and inject a known import map via reflection
        ModelInterpretationContext mic = new ModelInterpretationContext();

        @SuppressWarnings("unchecked")
        Map<String, String> injectedMap = new HashMap<>();
        injectedMap.put("alpha", "A");
        injectedMap.put("beta", "B");

        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, injectedMap);

        // Act: obtain a copy of the import map
        Map<String, String> copy = mic.getImportMapCopy();

        // Assert: the copy contains the same entries as the injected map
        assertEquals("Copy should be equal to the original map", injectedMap, copy);

        // Mutate the copy and verify the original map is unchanged
        copy.put("gamma", "G");
        assertFalse("Original map must not contain entries added to the copy",
                injectedMap.containsKey("gamma"));

        // Mutate the original map and verify the copy is unchanged
        injectedMap.put("delta", "D");
        assertFalse("Copy must not contain entries added to the original after copy",
                copy.containsKey("delta"));
    }
}
