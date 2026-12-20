package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the protected {@code validPreconditions} method of {@link PropertyAction}.
 * The method is exercised with several different attribute configurations
 * and element names to verify that it returns {@code true} only when the
 * required pre‑conditions are satisfied.
 */
public class PropertyAction_validPreconditions_1_STest {

    /**
     * A concrete subclass that exposes the protected {@code validPreconditions}
     * method as a public one for testing purposes.
     */
    private static class TestablePropertyAction extends PropertyAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String localName,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Helper: expose the protected method via a concrete subclass
        // --------------------------------------------------------------------
        TestablePropertyAction action = new TestablePropertyAction();

        // --------------------------------------------------------------------
        // 1. Happy path – correct element name, name attribute and value set
        // --------------------------------------------------------------------
        Attributes happyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(happyAttrs.getValue("name")).thenReturn("myProp");
        Mockito.when(happyAttrs.getValue("value")).thenReturn("myValue");
        Mockito.when(happyAttrs.getValue("resource")).thenReturn(null);

        boolean happyResult = action.callValidPreconditions(null, "property", happyAttrs);
        assertThat("validPreconditions should succeed for a well‑formed <property>", happyResult, is(true));

        // --------------------------------------------------------------------
        // 2. Wrong element name – should fail regardless of attributes
        // --------------------------------------------------------------------
        boolean wrongNameResult = action.callValidPreconditions(null, "notproperty", happyAttrs);
        assertThat("validPreconditions must reject an unexpected element name", wrongNameResult, is(false));

        // --------------------------------------------------------------------
        // 3. Missing 'name' attribute – must fail
        // --------------------------------------------------------------------
        Attributes missingNameAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingNameAttrs.getValue("name")).thenReturn(null);
        Mockito.when(missingNameAttrs.getValue("value")).thenReturn("someValue");
        Mockito.when(missingNameAttrs.getValue("resource")).thenReturn(null);

        boolean missingNameResult = action.callValidPreconditions(null, "property", missingNameAttrs);
        assertThat("validPreconditions must reject a <property> without a name attribute", missingNameResult, is(false));

        // --------------------------------------------------------------------
        // 4. Neither 'value' nor 'resource' supplied – must fail
        // --------------------------------------------------------------------
        Attributes missingValueAndResourceAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingValueAndResourceAttrs.getValue("name")).thenReturn("myProp");
        Mockito.when(missingValueAndResourceAttrs.getValue("value")).thenReturn(null);
        Mockito.when(missingValueAndResourceAttrs.getValue("resource")).thenReturn(null);

        boolean missingBothResult = action.callValidPreconditions(null, "property", missingValueAndResourceAttrs);
        assertThat("validPreconditions must reject a <property> without value or resource", missingBothResult, is(false));
    }
}
