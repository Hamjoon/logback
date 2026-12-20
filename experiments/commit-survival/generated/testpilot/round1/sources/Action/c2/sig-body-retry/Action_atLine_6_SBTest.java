package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    @Test
    public void testAtLine() {
        // Arrange: create a real context and inject a mock Locator that reports line number 42
        InterpretationContext parent = new InterpretationContext();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(parent);
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        ctx.setLocator(locator);

        // Act: invoke the protected method via a concrete subclass
        TestAction action = new TestAction();
        String result = action.callAtLine(ctx);

        // Assert: the returned string must contain the expected line number
        assertEquals("At line 42", result);
    }

    /**
     * Minimal concrete subclass of {@link Action} that exposes the protected {@code atLine}
     * method for testing purposes.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                throws ActionException {
            // No‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // No‑op for this test
        }

        /**
         * Public wrapper that forwards to the protected {@code atLine} implementation.
         */
        public String callAtLine(SaxEventInterpretationContext ic) {
            return super.atLine(ic);
        }
    }
}
