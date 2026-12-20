package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_subst_10_SBTest {

    @Test
    public void testSubst() {
        // -----------------------------------------------------------------
        // 1. Prepare a real Context with a known property
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        context.putProperty("myProp", "hello");

        // -----------------------------------------------------------------
        // 2. Create a spy of SaxEventInterpretationContext so we can verify
        //    that addError is invoked when substitution fails.
        // -----------------------------------------------------------------
        Action dummyAction = Mockito.mock(Action.class);
        // SaxEventInterpretationContext needs a Context and a SaxEventInterpreter.
        // The Action is not used by the constructor, so we mock the interpreter.
        SaxEventInterpreter dummyInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = Mockito.spy(new SaxEventInterpretationContext(context, dummyInterpreter));
        ic.setContext(context); // ContextAwareBase method – keep for clarity

        // -----------------------------------------------------------------
        // 3. Null input must return null and must not trigger an error
        // -----------------------------------------------------------------
        assertNull("subst(null) should return null", ic.subst(null));
        Mockito.verify(ic, Mockito.never())
                .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // -----------------------------------------------------------------
        // 4. Normal substitution – variable is present in the context
        // -----------------------------------------------------------------
        String withVar = "Value is ${myProp}";
        String expected = "Value is hello";
        assertEquals("Variable should be substituted", expected, ic.subst(withVar));
        // No error should have been recorded for a successful substitution
        Mockito.verify(ic, Mockito.never())
                .addError(Mockito.contains("Problem while parsing"), Mockito.any(Throwable.class));

        // -----------------------------------------------------------------
        // 5. Malformed variable expression – this forces OptionHelper to throw
        //    an IllegalArgumentException. The method must return the original
        //    string and log an error via addError().
        // -----------------------------------------------------------------
        String malformed = "bad ${";
        String result = ic.subst(malformed);
        assertEquals("On parsing error the original value must be returned", malformed, result);
        // Verify that addError was called exactly once with a message that contains
        // the expected prefix and the original value.
        Mockito.verify(ic, Mockito.times(1))
                .addError(Mockito.contains("Problem while parsing [" + malformed + "]"), Mockito.any(Throwable.class));
    }
}
