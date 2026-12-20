package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class Action_getLineColStr_5_SBTest {

    // Concrete subclass exposing the protected method for testing
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attr) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }

        // public wrapper to invoke the protected method
        public String invokeGetLineColStr(SaxEventInterpretationContext ic) {
            return super.getLineColStr(ic);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock Locator to return known line/column numbers
        Locator mockLocator = mock(Locator.class);
        when(mockLocator.getLineNumber()).thenReturn(42);
        when(mockLocator.getColumnNumber()).thenReturn(7);

        // Use a real SaxEventInterpretationContext and inject the mocked locator
        SaxEventInterpretationContext context = new SaxEventInterpretationContext();
        context.setLocator(mockLocator);

        // Create the test action
        TestAction action = new TestAction();

        // Act: invoke the method under test
        String result = action.invokeGetLineColStr(context);

        // Assert: verify the formatted string matches expectations
        assertEquals("line: 42, column: 7", result);
    }
}
