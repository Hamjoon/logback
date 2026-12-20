package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class Action_getLineNumber_4_STest {

    @Test
    public void testGetLineNumber() {
        // ----- happy path: all collaborators present and return a line number -----
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Locator mockLocator = Mockito.mock(Locator.class);

        Mockito.when(mockContext.getSaxEventInterpreter()).thenReturn(mockInterpreter);
        Mockito.when(mockInterpreter.getLocator()).thenReturn(mockLocator);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(42);

        int line = Action.getLineNumber(mockContext);
        assertEquals("Should return the line number supplied by the Locator", 42, line);

        // ----- edge cases: null arguments or missing collaborators -----
        // 1. null context – the current implementation throws NPE, so we assert that.
        try {
            Action.getLineNumber(null);
            fail("Expected NullPointerException for null context");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        // 2. context without interpreter
        SaxEventInterpretationContext ctxNoInterpreter = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoInterpreter.getSaxEventInterpreter()).thenReturn(null);
        assertEquals("Missing interpreter should yield -1", -1, Action.getLineNumber(ctxNoInterpreter));

        // 3. interpreter without locator
        SaxEventInterpreter interpreterNoLocator = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreterNoLocator.getLocator()).thenReturn(null);
        SaxEventInterpretationContext ctxNoLocator = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxNoLocator.getSaxEventInterpreter()).thenReturn(interpreterNoLocator);
        assertEquals("Missing locator should yield -1", -1, Action.getLineNumber(ctxNoLocator));
    }
}
