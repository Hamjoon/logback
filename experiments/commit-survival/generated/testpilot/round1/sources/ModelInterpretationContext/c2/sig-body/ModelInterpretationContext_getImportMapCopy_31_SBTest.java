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
        // Create the context instance
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Prepare a map with some entries and inject it via reflection
        Map<String, String> internalMap = new HashMap<>();
        internalMap.put("key1", "value1");
        internalMap.put("key2", "value2");

        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, internalMap);

        // Obtain a copy
        Map<String, String> copy = mic.getImportMapCopy();

        // The copy should contain the same entries
        assertEquals("Copy should be equal to the original map contents", internalMap, copy);

        // The copy must be a different instance (i.e., a true copy)
        assertNotSame("Copy should not be the same instance as the original map", internalMap, copy);

        // Mutating the copy must not affect the original internal map
        copy.put("key3", "value3");
        assertFalse("Original map should not contain the newly added entry from the copy",
                internalMap.containsKey("key3"));
    }
}
