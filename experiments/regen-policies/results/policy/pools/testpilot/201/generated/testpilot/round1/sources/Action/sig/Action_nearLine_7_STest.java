package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_STest {

    /**
     * Subclass exposing the protected {@code nearLine} method for testing.
     */
    private static class TestAction extends Action {
        // expose the protected method as public for the test
        public String callNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        TestAction action = new TestAction();

        // ---- scenario 1: null context should yield empty string
        String resultNull = action.callNearLine(null);
        assertThat("Result with null context should be empty", resultNull, isEmptyString());

        // ---- scenario 2: non‑null context should include the line number
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockCtx.getLineNumber()).thenReturn(42);

        String result = action.callNearLine(mockCtx);
        assertThat("Result should contain the line number", result, equalTo(" near line 42"));
    }
}
