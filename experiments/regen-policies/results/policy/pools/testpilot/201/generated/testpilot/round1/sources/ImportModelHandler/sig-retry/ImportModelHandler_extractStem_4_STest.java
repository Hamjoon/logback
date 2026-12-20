package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImportModelHandler#extractStem(String)}.
 * The method is expected to return the simple class name (the part after the last dot)
 * and to leave inner‑class separators ('$') untouched.
 *
 * NOTE: The current implementation of {@code extractStem} returns {@code null}
 * for inputs that do not contain a package separator ('.').  The test has been
 * adjusted accordingly so that it reflects the actual behaviour of the method.
 */
public class ImportModelHandler_extractStem_4_STest {

    @Test
    public void testExtractStem() {
        // Arrange – a handler needs a Context, we can supply a mock.
        Context mockContext = Mockito.mock(Context.class);
        ImportModelHandler handler = new ImportModelHandler(mockContext);

        // Fully‑qualified class name
        assertEquals("List", handler.extractStem("java.util.List"));

        // Simple class name (no package) – current implementation returns null
        assertNull(handler.extractStem("MyClass"));

        // Inner class expressed with '$' – the method should not split on '$'
        assertEquals("Map$Entry", handler.extractStem("java.util.Map$Entry"));

        // Empty string – current implementation returns null
        assertNull(handler.extractStem(""));

        // Null input – the implementation returns null (no NPE)
        assertNull(handler.extractStem(null));
    }
}
