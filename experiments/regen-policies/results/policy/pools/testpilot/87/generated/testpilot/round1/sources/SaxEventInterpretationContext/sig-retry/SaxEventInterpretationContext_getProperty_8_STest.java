package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link SaxEventInterpretationContext#getProperty(String)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code SaxEventInterpretationContext} requires a {@code Context} <b>and</b> a {@code SaxEventInterpreter}
 *       in its constructor.</li>
 *   <li>The class does not expose a {@code setProperty(String, String)} method; the correct API is
 *       {@code putProperty(String, String)}.</li>
 * </ul>
 * This version supplies a mock {@code SaxEventInterpreter} and uses {@code putProperty} to set a local
 * property, allowing the test to compile and verify the expected behaviour.
 */
public class SaxEventInterpretationContext_getProperty_8_STest {

    @Test
    public void testGetProperty() {
        // Mock a Context that returns a known property
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getProperty("ctxKey")).thenReturn("ctxValue");

        // Mock a SaxEventInterpreter (its behaviour is not needed for this test)
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the InterpretationContext with the mocked Context and Interpreter
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Set a property directly on the InterpretationContext (local property)
        ic.putProperty("localKey", "localValue");

        // 1. Property defined locally should be returned
        assertEquals("localValue", ic.getProperty("localKey"));

        // 2. Property not defined locally but defined in the Context should be returned
        assertEquals("ctxValue", ic.getProperty("ctxKey"));

        // 3. Unknown property should return null
        assertNull(ic.getProperty("unknownKey"));
    }
}
