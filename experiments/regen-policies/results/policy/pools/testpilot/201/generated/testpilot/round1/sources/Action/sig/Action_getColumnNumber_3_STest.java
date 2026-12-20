package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Action#getColumnNumber(SaxEventInterpretationContext)}.
 */
public class Action_getColumnNumber_3_STest {

    /**
     * Concrete subclass exposing the protected {@code getColumnNumber} method for testing.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name,
                          java.util.Map<String, String> attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext ic) throws ActionException {
            // no‑op for test
        }

        /** Public wrapper to invoke the protected method. */
        int publicGetColumnNumber(SaxEventInterpretationContext ic) {
            return super.getColumnNumber(ic);
        }
    }

    @Test
    public void testGetColumnNumber() {
        TestAction action = new TestAction();

        // --------------------------------------------------------------------
        // Normal case: context provides a Locator that returns a specific column.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getColumnNumber()).thenReturn(123);
        Mockito.when(ctx.getLocator()).thenReturn(locator);

        int column = action.publicGetColumnNumber(ctx);
        assertEquals("Column number should be taken from the Locator", 123, column);

        // --------------------------------------------------------------------
        // Edge case 1: Locator is null – method should return -1.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoLocator.getLocator()).thenReturn(null);

        int columnNoLocator = action.publicGetColumnNumber(ctxNoLocator);
        assertEquals("When Locator is null, column number should be -1", -1, columnNoLocator);

        // --------------------------------------------------------------------
        // Edge case 2: Interpretation context itself is null – method should return -1.
        // --------------------------------------------------------------------
        int columnNullContext = action.publicGetColumnNumber(null);
        assertEquals("When context is null, column number should be -1", -1, columnNullContext);
    }
}
