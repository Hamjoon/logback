package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addImport_30_SBDTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext instance with a suitable Context
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: add a first import
        mic.addImport("List", "java.util.List");

        // Use reflection to obtain the private importMap field
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        // Assert: the map contains the newly added entry
        assertEquals("Import map should contain exactly one entry", 1, importMap.size());
        assertEquals("java.util.List", importMap.get("List"));

        // Act: add another import with the same stem but a different fully‑qualified name
        mic.addImport("List", "java.awt.List");

        // Assert: the entry is overwritten, not duplicated
        assertEquals("Import map should still contain exactly one entry after overwrite", 1, importMap.size());
        assertEquals("java.awt.List", importMap.get("List"));
    }
}
