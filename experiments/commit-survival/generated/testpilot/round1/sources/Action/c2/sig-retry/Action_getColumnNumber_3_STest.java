package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Action#getColumnNumber(SaxEventInterpretationContext)}.
 */
public class Action_getColumnNumber_3_STest {

    /**
     * Verifies that {@code getColumnNumber} returns the column number supplied by the
     * {@link Locator} obtained from the {@link SaxEventInterpreter} inside the
     * {@link SaxEventInterpretationContext}.
     */
    @Test
    public void testGetColumnNumber() {
        // Arrange – create mocks for the context hierarchy
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Locator locator = Mockito.mock(Locator.class);

        // Stub the call chain: ctx -> interpreter -> locator -> column number
        Mockito.when(ctx.getSaxEventInterpreter()).thenReturn(interpreter);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);
        Mockito.when(locator.getColumnNumber()).thenReturn(42);

        // Create a concrete Action instance (the class is abstract)
        Action action = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext interpretationContext,
                              String name,
                              Attributes attributes) throws ActionException {
                // no‑op for this test
            }

            @Override
            public void end(SaxEventInterpretationContext interpretationContext,
                            String name) throws ActionException {
                // no‑op for this test
            }
        };

        // Act – invoke the protected method via the concrete subclass
        int column = action.getColumnNumber(ctx);

        // Assert – the column number should be the one we stubbed
        assertEquals("The column number returned by Action#getColumnNumber should match the Locator's value.",
                     42, column);
    }
}
