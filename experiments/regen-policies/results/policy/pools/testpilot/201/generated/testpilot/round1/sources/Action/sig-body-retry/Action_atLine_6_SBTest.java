package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    /**
     * Concrete subclass of {@link Action} that exposes {@code atLine} for testing.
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

        // Mock the static getLineNumber method to return a deterministic value.
        try (MockedStatic<Action> mocked = Mockito.mockStatic(Action.class)) {
            mocked.when(() -> Action.getLineNumber(Mockito.any()))
                  .thenReturn(42);

            // Act
            String result = action.callAtLine(mockContext);

            // Assert
            assertEquals("At line 42", result);
        }
    }
}
