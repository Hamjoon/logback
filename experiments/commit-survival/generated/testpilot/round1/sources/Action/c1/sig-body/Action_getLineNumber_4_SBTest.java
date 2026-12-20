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
        // Case 1: SaxEventInterpretationContext returns null interpreter -> -1
        SaxEventInterpretationContext ctxNoInterpreter = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);
        int resultNoInterpreter = Action.getLineNumber(ctxNoInterpreter);
        assertEquals("When interpreter is null, line number should be -1", -1, resultNoInterpreter);

        // Case 2: Interpreter present but its locator is null -> -1
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        Mockito.when(interpreterNoLocator.getLocator()).thenReturn(null);
        int resultNoLocator = Action.getLineNumber(ctxNoLocator);
        assertEquals("When locator is null, line number should be -1", -1, resultNoLocator);

        // Case 3: Locator returns a concrete line number -> that number
        SaxEventInterpretationContext ctxWithLocator = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterWithLocator = Mockito.mock(SaxEventInterpreter.class);
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(ctxWithLocator.getSaxEventInterpreter()).thenReturn(interpreterWithLocator);
        Mockito.when(interpreterWithLocator.getLocator()).thenReturn(locator);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        int resultWithLine = Action.getLineNumber(ctxWithLocator);
        assertEquals("When locator provides line number, it should be returned", 42, resultWithLine);
    }
}
