package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_getColumnNumber_3_SBTest {

    // Subclass exposing the protected method for testing
    private static class TestAction extends Action {
        int callGetColumnNumber(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    @Test
    public void testGetColumnNumber() {
        TestAction action = new TestAction();

        // Scenario 1: interpreter is null -> should return -1
        SaxEventInterpretationContext ctxNoInterpreter = mock(SaxEventInterpretationContext.class);
        when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);
        assertEquals("When interpreter is null, column number should be -1",
                -1, action.callGetColumnNumber(ctxNoInterpreter));

        // Scenario 2: interpreter present but locator is null -> should return -1
        SaxEventInterpretationContext ctxNoLocator = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = mock(SaxEventInterpreter.class);
        when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        when(interpreterNoLocator.getLocator()).thenReturn(null);
        assertEquals("When locator is null, column number should be -1",
                -1, action.callGetColumnNumber(ctxNoLocator));

        // Scenario 3: locator provides a column number -> should return that number
        SaxEventInterpretationContext ctxWithLocator = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterWithLocator = mock(SaxEventInterpreter.class);
        Locator locator = mock(Locator.class);
        when(ctxWithLocator.getSaxEventInterpreter()).thenReturn(interpreterWithLocator);
        when(interpreterWithLocator.getLocator()).thenReturn(locator);
        when(locator.getColumnNumber()).thenReturn(42);
        assertEquals("When locator returns column 42, method should return 42",
                42, action.callGetColumnNumber(ctxWithLocator));
    }
}
