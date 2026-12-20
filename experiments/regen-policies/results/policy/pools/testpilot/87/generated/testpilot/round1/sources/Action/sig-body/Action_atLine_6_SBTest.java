package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    /**
     * Concrete subclass that exposes {@code atLine} and overrides {@code getLineNumber}
     * so we can control the line number used in the message.
     */
    private static class TestAction extends Action {
        private final int lineNumber;

        TestAction(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        @Override
        protected int getLineNumber(SaxEventInterpretationContext intercon) {
            // Ignore the supplied context – return the preset line number.
            return lineNumber;
        }

        /** Public wrapper that simply forwards to the protected {@code atLine}. */
        String callAtLine(SaxEventInterpretationContext ctx) {
            return super.atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        // Arrange: a known line number and a mock context (the context is not used
        // by our overridden getLineNumber, but we provide one to satisfy the method signature).
        final int expectedLine = 123;
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        TestAction action = new TestAction(expectedLine);

        // Act: invoke the method under test.
        String result = action.callAtLine(mockContext);

        // Assert: the returned string must contain the expected line number.
        assertEquals("At line " + expectedLine, result);
    }
}
