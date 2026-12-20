package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.ActionException;

/**
 * Tests for {@link Action#getLineColStr(SaxEventInterpretationContext)}.
 */
public class Action_getLineColStr_5_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code getLineColStr}
     * method for testing. The abstract {@code begin} and {@code end} methods are
     * implemented with empty bodies because they are not needed for this test.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext context) throws ActionException {
            // no‑op for test
        }

        String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock the interpretation context to return known line/column numbers
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(10);
        Mockito.when(mockContext.getColumnNumber()).thenReturn(20);

        // Act: invoke the protected method via the test subclass
        TestAction action = new TestAction();
        String result = action.exposeGetLineColStr(mockContext);

        // Assert: the format should match the implementation in Action#getLineColStr
        assertEquals("line: 10, column: 20", result);
    }
}
