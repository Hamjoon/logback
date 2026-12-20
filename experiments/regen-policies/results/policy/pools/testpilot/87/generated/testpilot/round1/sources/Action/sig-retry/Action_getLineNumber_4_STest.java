package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Action_getLineNumber_4_STest {

    @Test
    public void testGetLineNumber() {
        // 1. Normal case: context returns a line number
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        when(ctx.getLineNumber()).thenReturn(42);
        int line = Action.getLineNumber(ctx);
        assertEquals("Should return the line number supplied by the context", 42, line);

        // 2. Context is null → should return -1
        assertEquals("Null context must yield -1", -1, Action.getLineNumber(null));

        // 3. Context returns -1 (e.g., no interpreter available) → should return -1
        SaxEventInterpretationContext ctxWithNoLine = mock(SaxEventInterpretationContext.class);
        when(ctxWithNoLine.getLineNumber()).thenReturn(-1);
        assertEquals("Context with no line number must yield -1", -1, Action.getLineNumber(ctxWithNoLine));
    }
}
