package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_SBTest {

    /**
     * Simple subclass that exposes the protected {@code nearLine} method for testing.
     * The abstract {@code begin} and {@code end} methods are implemented with empty bodies
     * because they are not needed for this test.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for this test
        }

        String callNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange: create a real context and inject a mocked Locator
        SaxEventInterpretationContext context = new SaxEventInterpretationContext();
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);
        context.setLocator(mockLocator);

        // Act: invoke the protected method via the test subclass
        TestAction action = new TestAction();
        String result = action.callNearLine(context);

        // Assert: verify the expected string format
        assertThat(result, is("Near line 42"));
    }
}
