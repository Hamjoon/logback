package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_subst_10_STest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and set a property
        ContextBase context = new ContextBase();
        context.putProperty("myKey", "myValue");

        // SaxEventInterpretationContext requires a Context and a Model (which can be null for this test)
        SaxEventInterpretationContext sic = new SaxEventInterpretationContext(context, null);

        // Act & Assert: known property substitution
        String inputWithKnownProp = "Value is ${myKey}";
        String expectedKnown = "Value is myValue";
        assertEquals(expectedKnown, sic.subst(inputWithKnownProp));

        // Act & Assert: unknown property should remain unchanged
        String inputWithUnknownProp = "Value is ${unknownKey}";
        String expectedUnknown = "Value is ${unknownKey}";
        assertEquals(expectedUnknown, sic.subst(inputWithUnknownProp));

        // Act & Assert: multiple substitutions in one string
        context.putProperty("secondKey", "secondValue");
        String multiInput = "${myKey} and ${secondKey}";
        String multiExpected = "myValue and secondValue";
        assertEquals(multiExpected, sic.subst(multiInput));

        // Act & Assert: substitution with system property (fallback)
        String javaHome = System.getProperty("java.home");
        String sysPropInput = "Home: ${java.home}";
        String sysPropExpected = "Home: " + javaHome;
        assertEquals(sysPropExpected, sic.subst(sysPropInput));
    }
}
