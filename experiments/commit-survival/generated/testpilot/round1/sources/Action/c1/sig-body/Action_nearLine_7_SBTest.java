package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_SBTest {

    /**
     * A concrete subclass of {@link Action} that exposes the protected {@code nearLine}
     * method and overrides {@code getLineNumber} so we can control the returned line number.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext context, String name,
                          Map<String, String> attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for this test
        }

        /** Exposes the protected {@code nearLine} method for testing. */
        public String callNearLine(SaxEventInterpretationContext ctx) {
            return super.nearLine(ctx);
        }

        /** Returns a deterministic line number so the test can verify the output. */
        @Override
        protected int getLineNumber(SaxEventInterpretationContext ctx) {
            return 42;
        }
    }

    @Test
    public void testNearLine() {
        // Arrange
        TestAction action = new TestAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        String result = action.callNearLine(mockContext);

        // Assert
        assertEquals("Near line 42", result);
    }
}
