package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getProperty_7_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a real Context and set a known property
        ContextBase context = new ContextBase();
        context.putProperty("testKey", "testValue");

        // Create the interpretation context with the prepared Context.
        // The second argument (SaxEventInterpreter) is not needed for this test,
        // so we can safely pass null.
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(context, null);

        // Act & Assert: known key should return the associated value
        assertEquals("testValue", interpretationContext.getProperty("testKey"));

        // Act & Assert: unknown key should return null
        assertNull(interpretationContext.getProperty("nonExistingKey"));
    }
}
