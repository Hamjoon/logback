package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code nearLine} method.
     */
    private static class TestAction extends Action {
        String callNearLine(SaxEventInterpretationContext ctx) {
            return super.nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange: mock the interpretation context and its interpreter to return a known line number.
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(mockCtx.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        Mockito.when(mockInterpreter.getLineNumber()).thenReturn(42);

        TestAction action = new TestAction();

        // Act: invoke the protected method via the public wrapper.
        String result = action.callNearLine(mockCtx);

        // Assert: the result should contain the line number supplied by the mock.
        assertNotNull("Result should not be null", result);
        assertThat("Result should mention the line number", result, Matchers.containsString("42"));

        // Verify interaction with the mock interpreter.
        Mockito.verify(mockInterpreter).getLineNumber();
    }
}
