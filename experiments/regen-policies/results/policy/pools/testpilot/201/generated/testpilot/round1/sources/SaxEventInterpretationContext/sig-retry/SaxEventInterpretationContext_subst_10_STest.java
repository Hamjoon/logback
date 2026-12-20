package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpretationContext#subst(String)}.
 */
public class SaxEventInterpretationContext_subst_10_STest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and put a property into it.
        ContextBase context = new ContextBase();
        context.putProperty("myProp", "value");

        // Mock a SaxEventInterpreter – SaxEventInterpretationContext needs it but does not use it for substitution.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Create the interpretation context under test.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(context, mockInterpreter);

        // Act & Assert: normal substitution.
        String input = "prefix-${myProp}-suffix";
        String expected = "prefix-value-suffix";
        assertEquals("Property should be substituted", expected, ic.subst(input));

        // Act & Assert: unknown property should be left unchanged.
        String unknown = "test-${unknown}";
        assertEquals("Unknown property should remain unchanged", unknown, ic.subst(unknown));

        // Act & Assert: null input should return null.
        assertNull("Null input should return null", ic.subst(null));
    }
}
