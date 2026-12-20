package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_SDTest {

    @Test
    public void testAddImport() {
        // Arrange: create a minimal Context and the object under test
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Act: add a couple of imports
        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // Assert: the imports are stored correctly
        assertEquals("java.util.List", mic.getImportMap().get("List"));
        assertEquals("java.util.Map", mic.getImportMap().get("Map"));
        assertEquals(2, mic.getImportMap().size());

        // Act: add another import with an existing stem to verify it overwrites the previous entry
        mic.addImport("List", "java.awt.List");

        // Assert: the value for the stem "List" has been replaced and the map size stays unchanged
        assertEquals("java.awt.List", mic.getImportMap().get("List"));
        assertEquals(2, mic.getImportMap().size());
    }
}
