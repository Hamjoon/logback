package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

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

        // The {@code Action} class in this version declares an abstract {@code end}
        // method that takes a {@code String} argument as well.
        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op for test
        }

        /** Public wrapper to invoke the protected method. */
        int publicGetColumnNumber(SaxEventInterpretationContext ic) {
            return super.getColumnNumber(ic);
        }
    }

    /**
     * Minimal concrete {@link SaxEventInterpretationContext} that allows us to
     * control the {@link Locator} returned by {@code getLocator()}.
     */
    private static class TestContext extends SaxEventInterpretationContext {
        private final Locator locator;

        TestContext(Locator locator) {
            this.locator = locator;
        }

        @Override
        public Locator getLocator() {
            return locator;
        }
    }

    @Test
    public void testGetColumnNumber() {
        TestAction action = new TestAction();

        // --------------------------------------------------------------------
        // Normal case: context provides a Locator that returns a specific column.
        // --------------------------------------------------------------------
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getColumnNumber()).thenReturn(123);
        SaxEventInterpretationContext ctx = new TestContext(locator);

        int column = action.publicGetColumnNumber(ctx);
        assertEquals("Column number should be taken from the Locator", 123, column);

        // --------------------------------------------------------------------
        // Edge case 1: Locator is null – method should return -1.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxNoLocator = new TestContext(null);

        int columnNoLocator = action.publicGetColumnNumber(ctxNoLocator);
        assertEquals("When Locator is null, column number should be -1", -1, columnNoLocator);

        // --------------------------------------------------------------------
        // Edge case 2: Interpretation context itself is null – method should return -1.
        // --------------------------------------------------------------------
        int columnNullContext = action.publicGetColumnNumber(null);
        assertEquals("When context is null, column number should be -1", -1, columnNullContext);
    }
}
