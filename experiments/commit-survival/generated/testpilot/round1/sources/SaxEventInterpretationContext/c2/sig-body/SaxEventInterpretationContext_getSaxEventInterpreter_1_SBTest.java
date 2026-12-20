package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#getSaxEventInterpreter()}.
 */
public class SaxEventInterpretationContext_getSaxEventInterpreter_1_SBTest {

    @Test
    public void testGetSaxEventInterpreter() {
        // Arrange: create a mock Context and the interpretation context under test
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(mockContext);

        // Act: retrieve the SaxEventInterpreter
        Object interpreter = interpretationContext.getSaxEventInterpreter();

        // Assert: the interpreter is non‑null and of the expected inner type
        assertNotNull("SaxEventInterpreter should not be null", interpreter);
        assertTrue("Returned object should be an instance of SaxEventInterpretationContext.SaxEventInterpreter",
                interpreter instanceof SaxEventInterpretationContext.SaxEventInterpreter);
    }
}
