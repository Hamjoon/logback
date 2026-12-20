package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class Action_nearLine_7_SBTest {

    /**
     * A concrete Action subclass that exposes the protected {@code nearLine} method
     * and overrides {@code getLineNumber} to return a deterministic value.
     */
    private static class TestAction extends Action {
        // Minimal implementations of the abstract methods.
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, java.util.Map<String, String> attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic) throws ActionException {
            // no‑op
        }

        // Override to return a fixed line number for testing.
        @Override
        protected int getLineNumber(SaxEventInterpretationContext ic) {
            return 42;
        }

        // Public wrapper to call the protected method under test.
        public String callNearLine(SaxEventInterpretationContext ic) {
            return super.nearLine(ic);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange: create the test Action and a dummy interpretation context.
        TestAction action = new TestAction();
        SaxEventInterpretationContext dummyContext = null; // not used because getLineNumber is overridden

        // Act: invoke the method under test.
        String result = action.callNearLine(dummyContext);

        // Assert: the result should contain the overridden line number.
        assertEquals("Near line 42", result);
    }
}
