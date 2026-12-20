package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code getLineColStr} method of {@link Action}.
 */
public class Action_getLineColStr_5_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code getLineColStr}
     * method for testing.  The abstract {@code begin} and {@code end} methods are
     * implemented as no‑ops because they are not relevant for this test.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext context, String elementName, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext context, String elementName) {
            // no‑op
        }

        String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock a SaxEventInterpretationContext that returns a Locator
        // with known line/column numbers.
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(7);
        Mockito.when(mockCtx.getLocator()).thenReturn(mockLocator);

        TestAction action = new TestAction();

        // Act: invoke the method under test
        String result = action.exposeGetLineColStr(mockCtx);

        // Assert: verify the formatted string matches the expected pattern
        assertEquals("line: 42, column: 7", result);
    }
}
