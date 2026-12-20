package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_29_SBDTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a fresh interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Act: add a first import
        mic.addImport("MyClass", "com.example.MyClass");

        // Use reflection to obtain the private importMap
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the expected entry
        assertNotNull("importMap should not be null", importMap);
        assertEquals("com.example.MyClass", importMap.get("MyClass"));
        assertTrue("importMap should contain the key 'MyClass'", importMap.containsKey("MyClass"));

        // Act: add a second import with the same stem to verify overriding behaviour
        mic.addImport("MyClass", "org.other.MyClass");

        // Re‑read the map (the same reference is still valid)
        assertEquals("org.other.MyClass", importMap.get("MyClass"));
    }
}
