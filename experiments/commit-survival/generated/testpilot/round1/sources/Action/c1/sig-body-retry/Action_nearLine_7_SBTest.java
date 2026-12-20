package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_SBTest {

    /**
     * A concrete subclass of {@link Action} that exposes the protected {@code nearLine}
     * method for testing.
     */
    private static class TestAction extends Action {

        @Override
        public void begin(SaxEventInterpretationContext context, String name,
                          Attributes attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for this test
        }

        /** Exposes the protected {@code nearLine} method for testing. */
        public String callNearLine(SaxEventInterpretationContext ctx) {
            return super.nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange
        TestAction action = new TestAction();

        // Mock the interpretation context and its locator to return line number 42
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockContext.getLocator()).thenReturn(mockLocator);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);

        // Act
        String result = action.callNearLine(mockContext);

        // Assert
        assertEquals("Near line 42", result);
    }
}
