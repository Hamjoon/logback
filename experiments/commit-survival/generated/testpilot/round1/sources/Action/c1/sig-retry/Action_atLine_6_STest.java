package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code atLine} method
     * and provides empty implementations for the abstract {@code begin} and
     * {@code end} methods required by {@link Action}.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name,
                          org.xml.sax.Attributes attributes) {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) {
            // no‑op for this test
        }

        String callAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }
    }

    /**
     * Minimal concrete {@link SaxEventInterpretationContext} that returns a
     * configurable line number.  The real {@code SaxEventInterpretationContext}
     * class does not expose a public setter for the line number, so we subclass
     * it and override {@code getLineNumber()} for the purpose of the test.
     */
    private static class DummyContext extends SaxEventInterpretationContext {
        private final int lineNumber;

        DummyContext(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }
    }

    @Test
    public void testAtLine() {
        // Arrange: a context that reports line number 42
        SaxEventInterpretationContext ctx = new DummyContext(42);

        // Act: invoke the protected method via the test subclass
        TestAction action = new TestAction();
        String result = action.callAtLine(ctx);

        // Assert: the returned string must contain the expected line number
        assertEquals(" at line 42", result);
    }
}
