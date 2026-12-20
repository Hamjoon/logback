package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_STest {

    /**
     * Concrete subclass exposing the protected {@code atLine} method for testing.
     */
    private static class TestAction extends Action {
        String callAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        // Arrange – create a mock context hierarchy that returns a known line number.
        SaxEventInterpretationContext mockSaxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext mockInterp = Mockito.mock(InterpretationContext.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        Mockito.when(mockSaxCtx.getInterpretationContext()).thenReturn(mockInterp);
        Mockito.when(mockInterp.getLocator()).thenReturn(mockLocator);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);

        TestAction action = new TestAction();

        // Act – invoke the protected method via the public wrapper.
        String resultWithContext = action.callAtLine(mockSaxCtx);
        String resultWithNull = action.callAtLine(null);

        // Assert – verify correct formatting and null‑safety.
        assertThat(resultWithContext, is(" at line 42"));
        assertThat(resultWithNull, is(""));
    }
}
