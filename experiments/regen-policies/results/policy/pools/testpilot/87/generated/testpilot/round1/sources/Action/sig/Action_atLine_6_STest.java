package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Action_atLine_6_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code atLine} method
     * for testing purposes.
     */
    private static class TestAction extends Action {
        String exposeAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        TestAction action = new TestAction();

        // 1. Null context should yield an empty string.
        assertEquals("Null context must return empty string", "", action.exposeAtLine(null));

        // 2. Context with a mocked interpreter should produce a descriptive string.
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        Mockito.when(mockCtx.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        Mockito.when(mockInterpreter.getLineNumber()).thenReturn(42);
        Mockito.when(mockInterpreter.getFileName()).thenReturn("test.xml");

        String result = action.exposeAtLine(mockCtx);

        // Verify that the result contains the expected line number and file name.
        assertThat(result, allOf(
                containsString("42"),
                containsString("test.xml")
        ));

        // The format should start with a space followed by "at line".
        assertThat(result, startsWith(" at line"));
    }
}
