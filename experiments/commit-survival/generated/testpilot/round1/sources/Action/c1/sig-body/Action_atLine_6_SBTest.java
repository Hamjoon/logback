package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the protected {@code atLine} method of {@link Action}.
 */
public class Action_atLine_6_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code atLine} method.
     */
    private static class ExposedAction extends Action {
        String callAtLine(SaxEventInterpretationContext ctx) {
            return atLine(ctx);
        }
    }

    @Test
    public void testAtLine() {
        // Arrange: mock a SaxEventInterpretationContext that returns a known line number.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockContext.getLineNumber()).thenReturn(57);

        // Act: invoke the protected method via the exposing subclass.
        ExposedAction action = new ExposedAction();
        String result = action.callAtLine(mockContext);

        // Assert: the result must contain the expected line number.
        assertEquals("At line 57", result);
    }
}
