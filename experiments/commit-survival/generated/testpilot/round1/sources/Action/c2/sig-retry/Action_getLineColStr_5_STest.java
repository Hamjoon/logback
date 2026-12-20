package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Action#getLineColStr(SaxEventInterpretationContext)}.
 */
public class Action_getLineColStr_5_STest {

    /**
     * Simple concrete {@link Action} that exposes the protected {@code getLineColStr}
     * method for testing.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes)
                throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }

        /** Exposes the protected method for testing. */
        public String exposeGetLineColStr(SaxEventInterpretationContext ic) {
            return super.getLineColStr(ic);
        }
    }

    @Test
    public void testGetLineColStr() {
        // Arrange: mock a Locator that returns known line/column numbers.
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(20);

        // Mock the SaxEventInterpretationContext to return the mocked Locator.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLocator()).thenReturn(mockLocator);

        TestAction action = new TestAction();

        // Act: invoke the protected method via the public wrapper.
        String lineColStr = action.exposeGetLineColStr(mockContext);

        // Assert: the format should match Logback's implementation.
        assertEquals("line: 10 column: 20", lineColStr);
    }
}
