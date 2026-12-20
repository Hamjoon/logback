package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Attributes;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code atLine} method.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for this test
        }

        /** Expose the protected method for testing. */
        public String callAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        // Arrange: create a context with line number 42
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext();
        ctx.setLineNumber(42);

        // Act: invoke the protected method via the concrete subclass
        TestAction action = new TestAction();
        String result = action.callAtLine(ctx);

        // Assert: the returned string should contain the expected line number
        assertEquals(" at line 42", result);
    }
}
