package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.Attributes;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_STest {

    /**
     * Concrete subclass exposing the protected {@code atLine} method for testing.
     */
    private static class TestAction extends Action {

        /** Expose the protected method for the test. */
        String callAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }

        /** No‑op implementation – required to make the class concrete. */
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // intentionally empty
        }

        /** No‑op implementation – required to make the class concrete. */
        @Override
        public void end(SaxEventInterpretationContext ic) throws ActionException {
            // intentionally empty
        }
    }

    @Test
    public void testAtLine() {
        // Arrange – create a mock context that returns a known line number.
        SaxEventInterpretationContext mockSaxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        Mockito.when(mockSaxCtx.getLocator()).thenReturn(mockLocator);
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
