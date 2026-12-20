package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code nearLine} method
     * and provides empty implementations for the abstract {@code Action} methods.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext interpretationContext,
                          String elementName,
                          Attributes attributes) {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext interpretationContext,
                        String elementName) {
            // no‑op for this test
        }

        /**
         * Public wrapper that simply forwards to the protected {@code nearLine}
         * implementation in {@link Action}.
         */
        String callNearLine(SaxEventInterpretationContext ctx) {
            return super.nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange ------------------------------------------------------------
        // Mock the interpretation context.
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);

        // Create a real SaxEventInterpreter and give it a mock Locator that
        // returns the desired line number.
        SaxEventInterpreter realInterpreter = new SaxEventInterpreter();
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        // ContentHandler (which SaxEventInterpreter implements) defines this method.
        realInterpreter.setDocumentLocator(mockLocator);

        // Wire the interpreter into the mocked context.
        Mockito.when(mockCtx.getSaxEventInterpreter()).thenReturn(realInterpreter);

        TestAction action = new TestAction();

        // Act ----------------------------------------------------------------
        String result = action.callNearLine(mockCtx);

        // Assert -------------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertThat("Result should mention the line number", result,
                Matchers.containsString("42"));

        // Verify that the locator was consulted for the line number.
        Mockito.verify(mockLocator).getLineNumber();
    }
}
