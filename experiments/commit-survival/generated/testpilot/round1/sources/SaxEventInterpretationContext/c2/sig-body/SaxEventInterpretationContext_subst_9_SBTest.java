package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_subst_9_SBTest {

    @Test
    public void testSubst() {
        // ----- arrange -------------------------------------------------------
        // mock the Logback Context – it is not used for the simple substitution we test
        Context mockContext = Mockito.mock(Context.class);

        // create a real SaxEventInterpretationContext and spy on it so we can verify addError()
        SaxEventInterpretationContext ic = Mockito.spy(new SaxEventInterpretationContext(mockContext, (Action) null, (Model) null));

        // 1) null input should return null
        assertNull("subst(null) must return null", ic.subst(null));

        // 2) normal variable substitution
        ic.putProperty("myVar", "value");
        String withVar = "prefix-${myVar}-suffix";
        String expected = "prefix-value-suffix";
        assertEquals("Variable should be substituted", expected, ic.subst(withVar));

        // 3) malformed variable triggers ScanException → addError() is called and original value is returned
        String malformed = "${unclosed";
        String result = ic.subst(malformed);
        // the method must return the original string when substitution fails
        assertEquals("When substitution fails the original value must be returned", malformed, result);
        // verify that addError was invoked with the expected message and a ScanException (or any Throwable)
        Mockito.verify(ic).addError(Mockito.eq("Problem while parsing [" + malformed + "]"), Mockito.any(Throwable.class));
    }
}
