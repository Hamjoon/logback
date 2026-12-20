package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyAction_validPreconditions_1_STest {

    // expose the protected method for testing
    private static class TestablePropertyAction extends PropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String localName,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, localName, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mocks
        SaxEventInterpretationContext ctx = mock(SaxEventInterpretationContext.class);
        Attributes okAttrs = mock(Attributes.class);
        when(okAttrs.getValue("name")).thenReturn("myProp");
        when(okAttrs.getValue("value")).thenReturn("myVal");

        Attributes missingNameAttrs = mock(Attributes.class);
        when(missingNameAttrs.getValue("name")).thenReturn(null);
        when(missingNameAttrs.getValue("value")).thenReturn("myVal");

        Attributes missingValueAttrs = mock(Attributes.class);
        when(missingValueAttrs.getValue("name")).thenReturn("myProp");
        when(missingValueAttrs.getValue("value")).thenReturn(null);

        TestablePropertyAction action = new TestablePropertyAction();

        // 1. Correct tag and both attributes present → true
        assertTrue("validPreconditions should succeed with proper tag and attributes",
                action.callValidPreconditions(ctx, "property", okAttrs));

        // 2. Wrong tag name → true (the method only validates attributes, not the element name)
        assertTrue("validPreconditions should succeed even when the element name is not 'property' " +
                        "(the method does not check the element name)",
                action.callValidPreconditions(ctx, "notproperty", okAttrs));

        // 3. Missing 'name' attribute → false
        assertFalse("validPreconditions should fail when the 'name' attribute is missing",
                action.callValidPreconditions(ctx, "property", missingNameAttrs));

        // 4. Missing 'value' attribute → false
        assertFalse("validPreconditions should fail when the 'value' attribute is missing",
                action.callValidPreconditions(ctx, "property", missingValueAttrs));
    }
}
