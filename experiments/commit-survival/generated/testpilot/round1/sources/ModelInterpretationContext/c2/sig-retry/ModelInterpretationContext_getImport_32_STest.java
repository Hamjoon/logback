package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_STest {

    @Test
    public void testGetImport() {
        // Arrange: create a mock Context (required by the constructor)
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Add a concrete import and a wildcard import.
        // The second argument is the alias (simple name) used for the import.
        mic.addImport("java.util.List", "List");   // exact import
        mic.addImport("java.io.*", "*");           // wildcard import

        // Act & Assert

        // 1. Exact import should be resolved to the fully‑qualified name
        assertEquals("java.util.List", mic.getImport("List"));

        // 2. Wildcard import should resolve by prefixing the package
        assertEquals("java.io.File", mic.getImport("File"));

        // 3. A fully‑qualified name (contains a dot) should be returned unchanged
        assertEquals("java.lang.String", mic.getImport("java.lang.String"));

        // 4. No matching import – should return null
        assertNull(mic.getImport("NonExistent"));
    }
}
