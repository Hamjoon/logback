package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_SBDTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a Context (required by ModelInterpretationContext's constructors)
        Context context = new ContextBase();

        // Use the constructor that accepts a Context instance.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: add a mapping from a simple name (stem) to a fully qualified class name.
        String stem = "MyClass";
        String fqcn = "com.example.project.MyClass";
        mic.addImport(stem, fqcn);

        // Assert: use reflection to obtain the private importMap field and verify its contents.
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        assertNotNull("importMap should have been initialised", importMap);
        assertEquals("importMap should contain exactly one entry", 1, importMap.size());
        assertEquals("The stored fully qualified class name should match the one added",
                fqcn, importMap.get(stem));
    }
}
