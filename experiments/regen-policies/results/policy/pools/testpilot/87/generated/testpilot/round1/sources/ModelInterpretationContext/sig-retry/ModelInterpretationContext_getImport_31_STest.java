package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getImport_31_STest {

    @Test
    public void testGetImport() {
        // Arrange: create a minimal Context and a ModelInterpretationContext instance.
        Context context = new ContextBase();
        // The Model argument is not needed for this test, so we pass null.
        ModelInterpretationContext mic = new ModelInterpretationContext(context, (Model) null);

        // Act: add a known import and query it.
        // addImport expects the fully‑qualified class name and the simple name (alias).
        mic.addImport("java.util.List", "List"); // maps simple name "List" -> "java.util.List"

        // Assert: the simple name resolves to the fully‑qualified class name.
        assertEquals("java.util.List", mic.getImport("List"));

        // Assert: a name that has not been imported returns null.
        assertNull(mic.getImport("Map"));
    }
}
