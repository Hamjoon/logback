package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Action#getLineColStr(SaxEventInterpretationContext)}.
 */
public class Action_getLineColStr_5_STest {

    /**
     * Simple concrete Action that exposes the protected {@code getLineColStr} method.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Map<String, String> attributes)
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
        // Arrange: mock a SaxEventInterpretationContext returning known line/column numbers.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(10);
        Mockito.when(mockContext.getColumnNumber()).thenReturn(20);

        TestAction action = new TestAction();

        // Act: invoke the protected method via the public wrapper.
        String lineColStr = action.exposeGetLineColStr(mockContext);

        // Assert: the format should match Logback's implementation.
        assertEquals("line: 10 column: 20", lineColStr);
    }
}
