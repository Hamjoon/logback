package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getLineColStr} method of {@link Action}.
 */
public class Action_getLineColStr_5_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getLineColStr}
     * method for testing.
     */
    private static class TestAction extends Action {
        String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock a SaxEventInterpretationContext that returns known line/column numbers
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockCtx.getLineNumber()).thenReturn(42);
        Mockito.when(mockCtx.getColumnNumber()).thenReturn(7);

        TestAction action = new TestAction();

        // Act: invoke the method under test
        String result = action.exposeGetLineColStr(mockCtx);

        // Assert: verify the formatted string matches the expected pattern
        assertEquals("line: 42, column: 7", result);
    }
}
