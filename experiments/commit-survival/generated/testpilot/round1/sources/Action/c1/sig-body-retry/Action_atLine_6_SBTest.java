package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code atLine} method
     * and provides no‑op implementations for the abstract {@code begin} and {@code end}
     * methods required by {@link Action}.
     */
    private static class ExposedAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                throws ActionException {
            // no‑op for the purpose of this test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for the purpose of this test
        }

        String callAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        // Arrange: create a concrete SaxEventInterpretationContext that returns a known line number.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext() {
            @Override
            public int getLineNumber() {
                return 57;
            }
        };

        // Act: invoke the protected method via the exposing subclass.
        ExposedAction action = new ExposedAction();
        String result = action.callAtLine(ctx);

        // Assert: the result must contain the expected line number.
        assertEquals("At line 57", result);
    }
}
