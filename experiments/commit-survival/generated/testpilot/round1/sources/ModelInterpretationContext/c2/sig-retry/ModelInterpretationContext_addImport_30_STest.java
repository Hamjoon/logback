package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_STest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext instance with a valid Context.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: add an import mapping.
        mic.addImport("MyClass", "com.example.MyClass");

        // Use reflection to obtain the internal import map.
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the expected entry.
        assertNotNull("Import map should not be null", importMap);
        assertEquals("com.example.MyClass", importMap.get("MyClass"));

        // Act: add another import with the same stem to verify that it overwrites the previous entry.
        mic.addImport("MyClass", "com.other.MyClass");

        // Assert: the map now contains the new value for the same stem.
        assertEquals("com.other.MyClass", importMap.get("MyClass"));
    }
}
