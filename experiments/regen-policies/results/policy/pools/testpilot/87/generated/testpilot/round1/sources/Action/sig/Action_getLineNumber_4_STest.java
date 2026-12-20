package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_getLineNumber_4_STest {

    @Test
    public void testGetLineNumber() {
        // 1. Normal case: context with a non‑null interpreter returning a line number
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(ctx.getInterpreter()).thenReturn(interpreter);
        when(interpreter.getLineNumber()).thenReturn(42);
        int line = Action.getLineNumber(ctx);
        assertEquals("Should return the line number supplied by the interpreter", 42, line);

        // 2. Context is null → should return -1
        assertEquals("Null context must yield -1", -1, Action.getLineNumber(null));

        // 3. Context with a null interpreter → should return -1
        SaxEventInterpretationContext ctxWithNullInterpreter = mock(SaxEventInterpretationContext.class);
        when(ctxWithNullInterpreter.getInterpreter()).thenReturn(null);
        assertEquals("Null interpreter must yield -1", -1, Action.getLineNumber(ctxWithNullInterpreter));
    }
}
