package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class Action_getColumnNumber_3_SBTest {

    /**
     * Subclass that exposes the protected {@code getColumnNumber} method for testing.
     */
    private static class TestAction extends Action {
        int getColumnNumberPublic(SaxEventInterpretationContext ctx) {
            return super.getColumnNumber(ctx);
        }
    }

    @Test
    public void testGetColumnNumber() {
        TestAction action = new TestAction();

        // -------------------------------------------------
        // Scenario 1: interpreter and locator are present -> return locator column number
        // -------------------------------------------------
        SaxEventInterpretationContext ctxWithLocator = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterWithLocator = mock(SaxEventInterpreter.class);
        Locator locator = mock(Locator.class);

        when(ctxWithLocator.getSaxEventInterpreter()).thenReturn(interpreterWithLocator);
        when(interpreterWithLocator.getLocator()).thenReturn(locator);
        when(locator.getColumnNumber()).thenReturn(42);

        int columnNumber = action.getColumnNumberPublic(ctxWithLocator);
        assertThat("Column number should be taken from locator", columnNumber, is(42));

        // -------------------------------------------------
        // Scenario 2: interpreter is null -> return -1
        // -------------------------------------------------
        SaxEventInterpretationContext ctxNoInterpreter = mock(SaxEventInterpretationContext.class);
        when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);

        columnNumber = action.getColumnNumberPublic(ctxNoInterpreter);
        assertThat("When interpreter is null, column number should be -1", columnNumber, is(-1));

        // -------------------------------------------------
        // Scenario 3: interpreter present but locator is null -> return -1
        // -------------------------------------------------
        SaxEventInterpretationContext ctxNoLocator = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = mock(SaxEventInterpreter.class);

        when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        when(interpreterNoLocator.getLocator()).thenReturn(null);

        columnNumber = action.getColumnNumberPublic(ctxNoLocator);
        assertThat("When locator is null, column number should be -1", columnNumber, is(-1));
    }
}
