package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getImportMapCopy_30_SBTest {

    @Test
    public void testGetImportMapCopy() throws Exception {
        // Create a fresh context – the concrete constructor is not important for this test.
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Prepare a map with a known entry and inject it into the private field 'importMap'.
        Map<String, String> internalMap = new HashMap<>();
        internalMap.put("originalKey", "originalValue");

        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, internalMap);

        // Obtain a copy via the method under test.
        Map<String, String> copy = mic.getImportMapCopy();

        // The copy must contain the same entry as the internal map.
        assertEquals("Copy should contain the same entries as the internal map", internalMap, copy);

        // Modifying the copy must NOT affect the internal map.
        copy.put("newKey", "newValue");

        // Retrieve the internal map again via reflection to verify it is unchanged.
        @SuppressWarnings("unchecked")
        Map<String, String> internalMapAfter = (Map<String, String>) importMapField.get(mic);
        assertFalse("Internal map should not contain the newly added key from the copy",
                internalMapAfter.containsKey("newKey"));
        assertEquals("Internal map size should remain unchanged after modifying the copy",
                1, internalMapAfter.size());
        assertEquals("originalValue", internalMapAfter.get("originalKey"));
    }
}
