package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentMatchers;

/**
 * Fixed test for {@link SaxEventInterpretationContext#subst(String)}.
 */
public class SaxEventInterpretationContext_subst_9_SBTest {

    @Test
    public void testSubst() {
        // ----- setup ---------------------------------------------------------
        // real context to hold a property for successful substitution
        ContextBase context = new ContextBase();
        context.putProperty("myVar", "myValue");

        // mock interpreter – it is not used by subst()
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);

        // spy the interpretation context so we can verify addError() calls
        SaxEventInterpretationContext ic = spy(new SaxEventInterpretationContext(context, interpreter));

        // ----- 1. null input --------------------------------------------------
        assertNull("subst(null) should return null", ic.subst(null));

        // ----- 2. normal variable substitution ---------------------------------
        String input = "Hello ${myVar}";
        String expected = "Hello myValue";
        assertEquals("Variable should be substituted", expected, ic.subst(input));

        // ----- 3. malformed variable triggers error handling -------------------
        String malformed = "${bad"; // missing closing brace -> ScanException
        String result = ic.subst(malformed);
        // the method must return the original string when an exception occurs
        assertEquals("On parsing error the original value must be returned", malformed, result);
        // verify that addError was invoked with a message containing the problematic value
        verify(ic, times(1)).addError(
                ArgumentMatchers.argThat(msg -> msg.startsWith("Problem while parsing [" + malformed + "]")),
                ArgumentMatchers.any(Exception.class));
    }
}
