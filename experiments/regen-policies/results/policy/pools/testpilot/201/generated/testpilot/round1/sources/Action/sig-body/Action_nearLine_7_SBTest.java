package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class Action_nearLine_7_SBTest {

    /**
     * A concrete subclass of {@link Action} that overrides {@code getLineNumber}
     * to return a deterministic value. This allows us to test the protected
     * {@code nearLine} method without needing a real {@link SaxEventInterpretationContext}
     * implementation.
     */
    private static class TestAction extends Action {
        private final int lineNumber;

        TestAction(int lineNumber) {
            this.lineNumber = lineNumber;
        }

        @Override
        protected int getLineNumber(SaxEventInterpretationContext intercon) {
            // Ignore the supplied context and return the preset line number.
            return lineNumber;
        }
    }

    @Test
    public void testNearLine() {
        // Arrange: create an Action that pretends the XML parser is at line 123.
        TestAction action = new TestAction(123);

        // Act: invoke the protected method via the subclass (it is visible here).
        String result = action.nearLine(null); // context is irrelevant for our override

        // Assert: the result should contain the expected line number.
        assertEquals("Near line 123", result);
    }
}
