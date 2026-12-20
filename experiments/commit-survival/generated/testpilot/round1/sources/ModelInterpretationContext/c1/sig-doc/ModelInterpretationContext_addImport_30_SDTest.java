package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_SDTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add an import and then replace it with another one
        mic.addImport("List", "java.util.List");
        mic.addImport("List", "java.util.ArrayList");

        // Use reflection to obtain the private importMap field
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the latest mapping for the stem "List"
        assertNotNull("importMap should not be null", importMap);
        assertEquals("java.util.ArrayList", importMap.get("List"));
        // Also verify that the map size is exactly 1 (no duplicate keys)
        assertEquals(1, importMap.size());
    }
}
