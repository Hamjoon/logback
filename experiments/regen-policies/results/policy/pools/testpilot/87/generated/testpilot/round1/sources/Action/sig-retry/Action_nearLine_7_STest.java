package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.LocationInfo;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code nearLine} method of {@link Action}.
 */
public class Action_nearLine_7_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code nearLine} method
     * and provides empty implementations for the abstract {@code begin} and {@code end}
     * methods required by {@link Action}.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op for this test
        }

        String callNearLine(SaxEventInterpretationContext ctx) {
            return nearLine(ctx);
        }
    }

    @Test
    public void testNearLine() {
        // Arrange – create a mock SaxEventInterpreter that returns a known LocationInfo
        LocationInfo locationInfo = new LocationInfo(42, 0, "test.xml");
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(mockInterpreter.getLocationInfo()).thenReturn(locationInfo);

        // Mock a Context (required by the SaxEventInterpretationContext constructor)
        Context mockContext = Mockito.mock(Context.class);

        // Build the interpretation context with the mocked interpreter and context
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act – invoke the protected method via the test subclass
        TestAction action = new TestAction();
        String result = action.callNearLine(ctx);

        // Assert – the result should contain the line number supplied by the mock
        assertNotNull("Result should not be null", result);
        assertThat("Result should mention the line number 42", result, Matchers.containsString("42"));
    }
}
