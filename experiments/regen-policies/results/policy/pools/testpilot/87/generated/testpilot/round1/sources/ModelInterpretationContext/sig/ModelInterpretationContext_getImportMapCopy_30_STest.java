package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getImportMapCopy_30_STest {

    @Test
    public void testGetImportMapCopy() {
        // Arrange: create a fresh interpretation context with a simple Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Act & Assert 1: the copy should be empty initially and be a different instance
        Map<String, String> copy1 = mic.getImportMapCopy();
        assertNotNull("Copy should never be null", copy1);
        assertTrue("Initial import map copy must be empty", copy1.isEmpty());

        // Act: add an import using the public API
        mic.addImport("myKey", "myValue");

        // Act & Assert 2: a new copy reflects the added entry
        Map<String, String> copy2 = mic.getImportMapCopy();
        assertNotSame("Each call should return a new map instance", copy1, copy2);
        assertEquals("Copy should contain exactly one entry", 1, copy2.size());
        assertEquals("Value associated with the key must match", "myValue", copy2.get("myKey"));

        // Act: modify the returned copy and ensure it does not affect the internal map
        copy2.remove("myKey");
        assertFalse("Removed key should no longer be present in the modified copy", copy2.containsKey("myKey"));

        // Assert 3: the internal import map is unchanged
        Map<String, String> copy3 = mic.getImportMapCopy();
        assertTrue("Internal import map must still contain the key after external modification", copy3.containsKey("myKey"));
        assertEquals("Internal map must still hold the original value", "myValue", copy3.get("myKey"));
    }
}
