package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_SBTest {

    /**
     * Simple subclass that exposes the protected {@code nearLine} method for testing.
     */
    private static class TestAction extends Action {
        String callNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange: mock the SaxEventInterpretationContext and its Locator
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Locator mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockContext.getLocator()).thenReturn(mockLocator);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);

        // Act: invoke the protected method via the test subclass
        TestAction action = new TestAction();
        String result = action.callNearLine(mockContext);

        // Assert: verify the expected string format
        assertThat(result, is("Near line 42"));
    }
}
