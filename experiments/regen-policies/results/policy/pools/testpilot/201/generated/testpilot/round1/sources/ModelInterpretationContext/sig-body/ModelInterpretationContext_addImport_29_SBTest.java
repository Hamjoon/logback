package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#addImport(String, String)}.
 */
public class ModelInterpretationContext_addImport_29_SBTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add an import mapping
        String stem = "myStem";
        String fqcn = "com.example.MyClass";
        mic.addImport(stem, fqcn);

        // Assert: the internal importMap contains the expected entry.
        // The importMap field is private; we reach it via reflection.
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        assertNotNull("importMap should have been initialised", importMap);
        assertTrue("importMap should contain the added stem", importMap.containsKey(stem));
        assertEquals("importMap should map stem to the fully qualified class name", fqcn, importMap.get(stem));
    }
}
