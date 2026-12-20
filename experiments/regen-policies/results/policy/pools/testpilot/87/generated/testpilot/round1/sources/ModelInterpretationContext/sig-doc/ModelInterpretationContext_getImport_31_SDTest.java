package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getImport_31_SDTest {

    @Test
    public void testGetImport() {
        // Arrange: create a minimal Context and a ModelInterpretationContext instance
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: register a known import mapping
        mic.addImport("myAppender", "ch.qos.logback.core.Appender");

        // Assert: known stem is resolved to the fully‑qualified class name
        assertEquals("ch.qos.logback.core.Appender", mic.getImport("myAppender"));

        // Assert: an unknown stem is returned unchanged
        assertEquals("unknownStem", mic.getImport("unknownStem"));

        // Assert: a null argument yields null
        assertNull(mic.getImport(null));
    }
}
