package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link Action#getColumnNumber(SaxEventInterpretationContext)}.
 */
public class Action_getColumnNumber_3_STest {

    /**
     * Concrete subclass that makes the protected {@code getColumnNumber} method
     * visible for the test.
     */
    private static class TestAction extends Action {
        // No‑op implementations of the abstract methods.
        @Override
        public void begin(SaxEventInterpretationContext interpretationContext, String name, java.util.Map<String, String> attributes) throws ActionException {
            // not needed for this test
        }

        @Override
        public void end(SaxEventInterpretationContext interpretationContext, String name) throws ActionException {
            // not needed for this test
        }

        /** Exposes the protected method for testing. */
        int exposeGetColumnNumber(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    @Test
    public void testGetColumnNumber() {
        // Arrange: mock the context and its locator.
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Locator mockLocator = mock(Locator.class);
        when(mockContext.getLocator()).thenReturn(mockLocator);
        when(mockLocator.getColumnNumber()).thenReturn(42);

        TestAction action = new TestAction();

        // Act: invoke the method under test.
        int column = action.exposeGetColumnNumber(mockContext);

        // Assert: the returned column number matches the locator's value.
        assertEquals("The column number should be taken from the Locator", 42, column);
    }
}
