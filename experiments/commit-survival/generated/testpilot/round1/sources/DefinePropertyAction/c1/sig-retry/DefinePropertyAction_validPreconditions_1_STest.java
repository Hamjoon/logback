package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link DefinePropertyAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 * The method is {@code protected}, therefore a small public wrapper is created inside the test.
 */
public class DefinePropertyAction_validPreconditions_1_STest {

    /**
     * Simple subclass that exposes the protected {@code validPreconditions} method.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                       String name,
                                       Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    /**
     * Helper that creates an {@link AttributesImpl} instance containing the supplied
     * name/value pairs.
     */
    private static Attributes attributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String attrName = nameValuePairs[i];
            String attrValue = nameValuePairs[i + 1];
            // (uri, localName, qName, type, value)
            attrs.addAttribute("", "", attrName, "CDATA", attrValue);
        }
        return attrs;
    }

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Arrange – common test fixtures
        // -----------------------------------------------------------------
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // 1. Both required attributes (name & value) are present → true
        // -----------------------------------------------------------------
        Attributes attrs1 = attributes("name", "myProp", "value", "myValue");
        assertThat("Both name and value present should be valid",
                action.callValidPreconditions(ic, "define", attrs1), is(true));

        // -----------------------------------------------------------------
        // 2. Missing 'name' attribute → false
        // -----------------------------------------------------------------
        Attributes attrs2 = attributes("value", "myValue"); // no name
        assertThat("Missing name attribute should be invalid",
                action.callValidPreconditions(ic, "define", attrs2), is(false));

        // -----------------------------------------------------------------
        // 3. Missing 'value' attribute → false
        // -----------------------------------------------------------------
        Attributes attrs3 = attributes("name", "myProp"); // no value
        assertThat("Missing value attribute should be invalid",
                action.callValidPreconditions(ic, "define", attrs3), is(false));

        // -----------------------------------------------------------------
        // 4. Empty 'name' attribute (zero‑length string) → false
        // -----------------------------------------------------------------
        Attributes attrs4 = attributes("name", "", "value", "myValue");
        assertThat("Empty name attribute should be invalid",
                action.callValidPreconditions(ic, "define", attrs4), is(false));
    }
}
