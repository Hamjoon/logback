package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_SDTest {

    @SuppressWarnings("unchecked")
    private Map<String, String> getImportMapViaReflection(ModelInterpretationContext mic) throws Exception {
        // The field name in the actual Logback source is "importMap".
        // If the implementation changes, adjust the field name accordingly.
        Field f = ModelInterpretationContext.class.getDeclaredField("importMap");
        f.setAccessible(true);
        return (Map<String, String>) f.get(mic);
    }

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a minimal Context and the object under test
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Act: add a couple of imports
        mic.addImport("List", "java.util.List");
        mic.addImport("Map", "java.util.Map");

        // Retrieve the internal import map via reflection
        Map<String, String> importMap = getImportMapViaReflection(mic);

        // Assert: the imports are stored correctly
        assertEquals("java.util.List", importMap.get("List"));
        assertEquals("java.util.Map", importMap.get("Map"));
        assertEquals(2, importMap.size());

        // Act: add another import with an existing stem to verify it overwrites the previous entry
        mic.addImport("List", "java.awt.List");

        // Retrieve the map again (the same instance is expected)
        importMap = getImportMapViaReflection(mic);

        // Assert: the value for the stem "List" has been replaced and the map size stays unchanged
        assertEquals("java.awt.List", importMap.get("List"));
        assertEquals(2, importMap.size());
    }
}
