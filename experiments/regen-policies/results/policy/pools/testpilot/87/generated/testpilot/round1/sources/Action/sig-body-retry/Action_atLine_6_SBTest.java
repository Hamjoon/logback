package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    /**
     * Concrete subclass that exposes {@code atLine} and provides no‑op implementations
     * for the abstract {@code begin} and {@code end} methods required by {@link Action}.
     */
    private static class TestAction extends Action {

        /** Public wrapper that simply forwards to the protected {@code atLine}. */
        String callAtLine(SaxEventInterpretationContext ctx) {
            return super.atLine(ctx);
        }

        // -----------------------------------------------------------------
        //  Required abstract methods – they are not used in this test.
        // -----------------------------------------------------------------
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) {
            // no‑op
        }
    }

    @Test
    public void testAtLine() {
        // Arrange: a known line number and a mock context that returns this line number.
        final int expectedLine = 123;

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockContext.getLocator()).thenReturn(mockLocator);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(expectedLine);

        TestAction action = new TestAction();

        // Act: invoke the method under test.
        String result = action.callAtLine(mockContext);

        // Assert: the returned string must contain the expected line number.
        assertEquals("At line " + expectedLine, result);
    }
}
