package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_getLineColStr_5_SBTest {

    /**
     * A concrete subclass that makes the protected {@code getLineColStr} method
     * publicly accessible for testing and provides empty implementations for the
     * abstract methods of {@link Action}.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext interpretationContext, String elementName,
                          org.xml.sax.Attributes attributes) {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext interpretationContext, String elementName) {
            // no‑op for test
        }

        @Override
        public void finish(SaxEventInterpretationContext interpretationContext) {
            // no‑op for test
        }

        public String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock a Locator that returns known line/column numbers
        Locator mockLocator = mock(Locator.class);
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);

        // Mock the SaxEventInterpretationContext to return the mocked Locator
        SaxEventInterpretationContext mockCtx = mock(SaxEventInterpretationContext.class);
        when(mockCtx.getLocator()).thenReturn(mockLocator);

        TestAction action = new TestAction();

        // Act: invoke the method under test
        String result = action.exposeGetLineColStr(mockCtx);

        // Assert: verify the format and values
        assertEquals("line: 42, column: 7", result);
    }
}
