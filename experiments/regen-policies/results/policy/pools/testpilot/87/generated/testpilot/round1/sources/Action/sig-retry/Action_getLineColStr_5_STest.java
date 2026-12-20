package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class Action_getLineColStr_5_STest {

    /**
     * Concrete subclass that implements the abstract methods of {@link Action}
     * and exposes the protected {@code getLineColStr} method for testing.
     */
    private static class TestAction extends Action {

        /** expose the protected method */
        String exposeGetLineColStr(SaxEventInterpretationContext ctx) {
            return super.getLineColStr(ctx);
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract methods required by Action
        // -----------------------------------------------------------------
        @Override
        public void begin(InterpretationContextBase ic, String name, Attributes attributes) throws ActionException {
            // no‑op for the purpose of this test
        }

        @Override
        public void end(InterpretationContextBase ic, String name) throws ActionException {
            // no‑op for the purpose of this test
        }
    }

    @Test
    public void testGetLineColStr() throws Exception {
        // -------------------------------------------------
        // Scenario 1 – a Locator is present in the context
        // -------------------------------------------------
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        Mockito.when(locator.getColumnNumber()).thenReturn(7);

        // Mock the InterpretationContextBase to return the locator
        InterpretationContextBase ic = Mockito.mock(InterpretationContextBase.class);
        Mockito.when(ic.getLocator()).thenReturn(locator);

        // Mock the SaxEventInterpretationContext to return the mocked ic
        SaxEventInterpretationContext saxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(saxCtx.getInterpretationContext()).thenReturn(ic);

        TestAction action = new TestAction();
        String result = action.exposeGetLineColStr(saxCtx);

        // Logback formats the string as "line=XX, column=YY"
        assertThat(result, allOf(
                containsString("line=42"),
                containsString("column=7")
        ));

        // -------------------------------------------------
        // Scenario 2 – the Locator is null
        // -------------------------------------------------
        InterpretationContextBase icNoLoc = Mockito.mock(InterpretationContextBase.class);
        Mockito.when(icNoLoc.getLocator()).thenReturn(null);
        SaxEventInterpretationContext saxCtxNoLoc = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(saxCtxNoLoc.getInterpretationContext()).thenReturn(icNoLoc);

        String emptyResult = action.exposeGetLineColStr(saxCtxNoLoc);
        assertEquals("", emptyResult);
    }
}
