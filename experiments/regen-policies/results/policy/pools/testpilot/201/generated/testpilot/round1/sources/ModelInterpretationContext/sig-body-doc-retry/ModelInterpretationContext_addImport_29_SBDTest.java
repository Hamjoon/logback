package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#addImport(String, String)}.
 */
public class ModelInterpretationContext_addImport_29_SBDTest {

    @Test
    public void testAddImport() throws Exception {
        // Arrange: create a fresh interpretation context with a suitable Context instance
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: add a known import
        mic.addImport("List", "java.util.List");

        // Assert: the private importMap contains the expected entry
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> importMap = (Map<String, String>) importMapField.get(mic);

        assertNotNull("importMap should have been initialised", importMap);
        assertEquals("java.util.List", importMap.get("List"));
    }
}
