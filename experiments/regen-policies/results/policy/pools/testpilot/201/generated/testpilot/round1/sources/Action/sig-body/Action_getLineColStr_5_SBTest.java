package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_getLineColStr_5_SBTest {

    /**
     * A concrete subclass that makes the protected {@code getLineColStr} method
     * publicly accessible for testing.
     */
    private static class TestAction extends Action {
        public String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: create a mock interpretation context that returns known line/column numbers
        SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
        when(mockCtx.getLineNumber()).thenReturn(42);
        when(mockCtx.getColumnNumber()).thenReturn(7);

        TestAction action = new TestAction();

        // Act: invoke the method under test
        String result = action.exposeGetLineColStr(mockCtx);

        // Assert: verify the format and values
        assertEquals("line: 42, column: 7", result);
    }
}
