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
        // ---------- case 1: interpretation context returns null interpreter ----------
        SaxEventInterpretationContext ctxNoInterpreter = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);
        int resultNoInterpreter = Action.getLineNumber(ctxNoInterpreter);
        assertEquals("When interpreter is null the method should return -1", -1, resultNoInterpreter);

        // ---------- case 2: interpreter present but locator is null ----------
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        Mockito.when(interpreterNoLocator.getLocator()).thenReturn(null);
        int resultNoLocator = Action.getLineNumber(ctxNoLocator);
        assertEquals("When locator is null the method should return -1", -1, resultNoLocator);

        // ---------- case 3: interpreter and locator present, locator returns a line number ----------
        SaxEventInterpretationContext ctxWithLine = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterWithLine = Mockito.mock(SaxEventInterpreter.class);
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(ctxWithLine.getSaxEventInterpreter()).thenReturn(interpreterWithLine);
        Mockito.when(interpreterWithLine.getLocator()).thenReturn(locator);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        int resultWithLine = Action.getLineNumber(ctxWithLine);
        assertEquals("When locator provides a line number the method should return it", 42, resultWithLine);
    }
}
