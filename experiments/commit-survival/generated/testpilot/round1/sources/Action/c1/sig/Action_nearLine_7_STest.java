package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Action_nearLine_7_STest {

    /**
     * Concrete subclass of {@link Action} that exposes the protected {@code nearLine}
     * method for testing. The abstract {@code begin} and {@code end} methods are
     * implemented as no‑ops.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }

        /** Public wrapper that simply forwards to the protected method under test. */
        public String callNearLine(SaxEventInterpretationContext ic) {
            return nearLine(ic);
        }
    }

    @Test
    public void testNearLine() {
        // --- happy path: a non‑null context with a Locator that returns a line number ---
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctx.getLocator()).thenReturn(locator);

        TestAction action = new TestAction();
        String result = action.callNearLine(ctx);
        assertEquals(" at line 42", result);

        // --- null context should yield an empty string ---
        assertEquals("", action.callNearLine(null));

        // --- context with a null Locator should also yield an empty string ---
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoLocator.getLocator()).thenReturn(null);
        assertEquals("", action.callNearLine(ctxNoLocator));
    }
}
