package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Action#getLineColStr(SaxEventInterpretationContext)}.
 */
public class Action_getLineColStr_5_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code getLineColStr}
     * method for testing.
     */
    private static class TestAction extends Action {
        String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock the interpreter to return known line/column numbers
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(mockInterpreter.getLineNumber()).thenReturn(10);
        Mockito.when(mockInterpreter.getColumnNumber()).thenReturn(20);

        // Mock the interpretation context to return the mocked interpreter
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);

        // Act: invoke the protected method via the test subclass
        TestAction action = new TestAction();
        String result = action.exposeGetLineColStr(mockContext);

        // Assert: the format should match the implementation in Action#getLineColStr
        assertEquals("line: 10, column: 20", result);
    }
}
