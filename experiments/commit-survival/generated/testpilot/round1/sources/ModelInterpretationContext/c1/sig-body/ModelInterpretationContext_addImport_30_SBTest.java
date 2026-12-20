package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_SBTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add an import mapping
        String stem = "myStem";
        String fqcn = "com.example.MyClass";
        mic.addImport(stem, fqcn);

        // Use reflection to access the private importMap field
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the expected entry
        assertNotNull("importMap should not be null", importMap);
        assertEquals("Map should contain exactly one entry", 1, importMap.size());
        assertTrue("Map should contain the stem as key", importMap.containsKey(stem));
        assertEquals("The fully qualified class name should match", fqcn, importMap.get(stem));
    }
}
