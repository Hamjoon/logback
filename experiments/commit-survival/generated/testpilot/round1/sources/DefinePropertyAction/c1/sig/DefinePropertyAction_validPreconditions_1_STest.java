package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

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

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Arrange – common test fixtures
        // -----------------------------------------------------------------
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1. Both required attributes (name & value) are present → true
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");
        assertThat("Both name and value present should be valid",
                action.callValidPreconditions(ic, "define", attrs), is(true));

        // -----------------------------------------------------------------
        // 2. Missing 'name' attribute → false
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("name")).thenReturn(null); // name missing
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");
        assertThat("Missing name attribute should be invalid",
                action.callValidPreconditions(ic, "define", attrs), is(false));

        // -----------------------------------------------------------------
        // 3. Missing 'value' attribute → false
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("name")).thenReturn("myProp");
        Mockito.when(attrs.getValue("value")).thenReturn(null); // value missing
        assertThat("Missing value attribute should be invalid",
                action.callValidPreconditions(ic, "define", attrs), is(false));

        // -----------------------------------------------------------------
        // 4. Empty 'name' attribute (zero‑length string) → false
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("name")).thenReturn("");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");
        assertThat("Empty name attribute should be invalid",
                action.callValidPreconditions(ic, "define", attrs), is(false));
    }
}
