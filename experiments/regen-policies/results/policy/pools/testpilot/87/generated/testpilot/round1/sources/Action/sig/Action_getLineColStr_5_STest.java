package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Action_getLineColStr_5_STest {

    // Simple concrete subclass to expose the protected method
    private static class TestAction extends Action {
        String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }
    }

    @Test
    public void testGetLineColStr() {
        // ---------- scenario 1: locator present ----------
        // Mock the SAX Locator
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        Mockito.when(locator.getColumnNumber()).thenReturn(7);

        // Mock the InterpretationContext to return the locator
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Mockito.when(ic.getLocator()).thenReturn(locator);

        // Mock the SaxEventInterpretationContext to return the InterpretationContext
        SaxEventInterpretationContext saxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(saxCtx.getInterpretationContext()).thenReturn(ic);

        TestAction action = new TestAction();
        String result = action.exposeGetLineColStr(saxCtx);

        // The exact format used by Logback is "line=XX, column=YY"
        assertThat(result, allOf(
                containsString("line=42"),
                containsString("column=7")
        ));

        // ---------- scenario 2: locator is null ----------
        InterpretationContext icNoLoc = Mockito.mock(InterpretationContext.class);
        Mockito.when(icNoLoc.getLocator()).thenReturn(null);
        SaxEventInterpretationContext saxCtxNoLoc = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(saxCtxNoLoc.getInterpretationContext()).thenReturn(icNoLoc);

        String emptyResult = action.exposeGetLineColStr(saxCtxNoLoc);
        assertEquals("", emptyResult);
    }
}
