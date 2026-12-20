package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    /**
     * Concrete subclass of {@link Action} that exposes {@code atLine} for testing
     * and overrides {@code getLineNumber} to return a deterministic value.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // No‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // No‑op for this test
        }

        @Override
        protected int getLineNumber(SaxEventInterpretationContext intercon) {
            // Return a fixed line number so the output is predictable
            return 42;
        }

        /**
         * Public wrapper that delegates to the protected {@code atLine} method.
         */
        public String callAtLine(SaxEventInterpretationContext ctx) {
            return super.atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        // Arrange
        TestAction action = new TestAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        String result = action.callAtLine(mockContext);

        // Assert
        assertEquals("At line 42", result);
    }
}
