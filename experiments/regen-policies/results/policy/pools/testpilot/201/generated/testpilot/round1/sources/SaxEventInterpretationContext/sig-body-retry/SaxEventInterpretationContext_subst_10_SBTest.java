package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#subst(String)}.
 */
public class SaxEventInterpretationContext_subst_10_SBTest {

    @Test
    public void testSubst() {
        // ------------------------------------------------------------
        // Arrange – create a context and a SaxEventInterpreter mock,
        // then a spy of the SaxEventInterpretationContext under test.
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext real = new SaxEventInterpretationContext(mockContext, mockInterpreter);
        SaxEventInterpretationContext ctx = Mockito.spy(real);

        // ------------------------------------------------------------
        // 1. Null input – should return null and not log any error.
        // ------------------------------------------------------------
        assertNull("subst(null) must return null", ctx.subst(null));
        Mockito.verify(ctx, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // ------------------------------------------------------------
        // 2. Normal substitution – a variable that can be resolved via the
        //    underlying Context must be replaced.
        // ------------------------------------------------------------
        Mockito.when(mockContext.getProperty("myVar")).thenReturn("myValue");
        String substituted = ctx.subst("${myVar}");
        assertEquals("Variable should be substituted", "myValue", substituted);
        Mockito.verify(ctx, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // ------------------------------------------------------------
        // 3. Malformed variable – OptionHelper.substVars throws an
        //    IllegalArgumentException; the method must log an error and
        //    return the original string unchanged.
        // ------------------------------------------------------------
        String badInput = "${unclosed";
        String returned = ctx.subst(badInput);
        assertEquals("On parsing error the original value must be returned", badInput, returned);
        Mockito.verify(ctx, Mockito.times(1))
               .addError(Mockito.eq("Problem while parsing [" + badInput + "]"), Mockito.any(Throwable.class));
    }
}
