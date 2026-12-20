package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;

public class Action_getLineNumber_4_SBTest {

    @Test
    public void testGetLineNumber() {
        // Scenario 1: SaxEventInterpretationContext returns null interpreter -> -1
        SaxEventInterpretationContext ctxNoInterpreter = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);
        assertEquals(-1, Action.getLineNumber(ctxNoInterpreter));

        // Scenario 2: Interpreter present but Locator is null -> -1
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        Mockito.when(interpreterNoLocator.getLocator()).thenReturn(null);
        assertEquals(-1, Action.getLineNumber(ctxNoLocator));

        // Scenario 3: Locator present and returns a line number -> that line number
        SaxEventInterpretationContext ctxWithLine = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterWithLine = Mockito.mock(SaxEventInterpreter.class);
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(ctxWithLine.getSaxEventInterpreter()).thenReturn(interpreterWithLine);
        Mockito.when(interpreterWithLine.getLocator()).thenReturn(locator);
        Mockito.when(locator.getLineNumber()).thenReturn(123);
        assertEquals(123, Action.getLineNumber(ctxWithLine));
    }
}
