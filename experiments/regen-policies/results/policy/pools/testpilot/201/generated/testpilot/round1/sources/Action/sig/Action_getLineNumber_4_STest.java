package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class Action_getLineNumber_4_STest {

    @Test
    public void testGetLineNumber() {
        // Scenario 1: normal flow – all objects present, locator returns a line number
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        Locator locator = mock(Locator.class);
        when(ctx.getInterpreter()).thenReturn(interpreter);
        when(interpreter.getLocator()).thenReturn(locator);
        when(locator.getLineNumber()).thenReturn(42);
        int line = Action.getLineNumber(ctx);
        assertThat(line, is(42));

        // Scenario 2: null context should yield -1
        assertThat(Action.getLineNumber(null), is(-1));

        // Scenario 3: context with null interpreter should yield -1
        SaxEventInterpretationContext ctxNoInterpreter = mock(SaxEventInterpretationContext.class);
        when(ctxNoInterpreter.getInterpreter()).thenReturn(null);
        assertThat(Action.getLineNumber(ctxNoInterpreter), is(-1));

        // Scenario 4: interpreter with null locator should yield -1
        SaxEventInterpretationContext ctxNoLocator = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreterNoLocator = mock(SaxEventInterpreter.class);
        when(ctxNoLocator.getInterpreter()).thenReturn(interpreterNoLocator);
        when(interpreterNoLocator.getLocator()).thenReturn(null);
        assertThat(Action.getLineNumber(ctxNoLocator), is(-1));
    }
}
