package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_29_STest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a mock Context and the ModelInterpretationContext under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private import map that addImport manipulates
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Act: add a first import
        mic.addImport("stem", "com.example.FirstClass");

        // Assert: the map contains the newly added entry
        assertEquals("com.example.FirstClass", importMap.get("stem"));

        // Act: add a second import with the same stem but a different fully‑qualified class name
        mic.addImport("stem", "com.example.SecondClass");

        // Assert: the entry has been replaced with the new value
        assertEquals("com.example.SecondClass", importMap.get("stem"));
        // Also verify that the map size is still 1 (no duplicate keys were created)
        assertEquals(1, importMap.size());
    }
}
