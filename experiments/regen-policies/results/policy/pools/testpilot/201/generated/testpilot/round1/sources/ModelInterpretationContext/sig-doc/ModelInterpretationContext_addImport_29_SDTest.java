package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_29_SDTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add an import and then overwrite it with another value
        mic.addImport("List", "java.util.List");
        mic.addImport("List", "java.awt.List");

        // Use reflection to obtain the private importMap field
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the latest mapping and only one entry
        assertEquals("java.awt.List", importMap.get("List"));
        assertEquals(1, importMap.size());
    }
}
