package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_29_STest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a dummy Context
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(new ContextBase());

        // Act: add an import and verify it is stored
        mic.addImport("MyClass", "com.example.MyClass");

        // Use reflection to obtain the private import map
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the expected entry
        assertEquals("Import map should contain exactly one entry", 1, importMap.size());
        assertEquals("com.example.MyClass", importMap.get("MyClass"));

        // Act: add another import with the same stem but a different fully‑qualified name
        mic.addImport("MyClass", "org.other.MyClass");

        // Re‑fetch the map (the same instance is still used)
        // Assert: the entry has been replaced, not duplicated
        assertEquals("Import map should still contain exactly one entry after replacement", 1, importMap.size());
        assertEquals("org.other.MyClass", importMap.get("MyClass"));
    }
}
