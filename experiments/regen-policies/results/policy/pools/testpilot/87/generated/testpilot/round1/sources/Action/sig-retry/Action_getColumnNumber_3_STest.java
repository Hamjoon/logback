package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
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
        public void begin(SaxEventInterpretationContext interpretationContext,
                          String name,
                          Attributes attributes) throws ActionException {
            // not needed for this test
        }

        @Override
        public void end(SaxEventInterpretationContext interpretationContext,
                        String name) throws ActionException {
            // not needed for this test
        }

        /** Exposes the protected method for testing. */
        int exposeGetColumnNumber(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    /**
     * Simple {@link SaxEventInterpretationContext} implementation that returns a
     * supplied {@link Locator}. This avoids the need to mock a non‑public method.
     */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {
        private final Locator locator;

        TestInterpretationContext(Locator locator) {
            this.locator = locator;
        }

        @Override
        public Locator getLocator() {
            return locator;
        }
    }

    @Test
    public void testGetColumnNumber() {
        // Arrange: mock the Locator that will be returned by the context.
        Locator mockLocator = mock(Locator.class);
        when(mockLocator.getColumnNumber()).thenReturn(42);

        // Use the test context that simply returns the mocked locator.
        SaxEventInterpretationContext testContext = new TestInterpretationContext(mockLocator);

        TestAction action = new TestAction();

        // Act: invoke the method under test.
        int column = action.exposeGetColumnNumber(testContext);

        // Assert: the returned column number matches the locator's value.
        assertEquals("The column number should be taken from the Locator", 42, column);
    }
}
