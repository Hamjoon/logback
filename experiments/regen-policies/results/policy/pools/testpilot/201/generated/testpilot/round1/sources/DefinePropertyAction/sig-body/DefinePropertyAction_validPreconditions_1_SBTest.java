package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class DefinePropertyAction_validPreconditions_1_SBTest {

    /**
     * Subclass that exposes the protected {@code validPreconditions} method for testing.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                       String elementName,
                                       Attributes attributes) {
            return super.validPreconditions(ic, elementName, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mocks for the context and the SAX attributes
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrsAll = Mockito.mock(Attributes.class);
        Attributes attrsMissingName = Mockito.mock(Attributes.class);
        Attributes attrsMissingClass = Mockito.mock(Attributes.class);
        Attributes attrsEmptyName = Mockito.mock(Attributes.class);
        Attributes attrsEmptyClass = Mockito.mock(Attributes.class);

        // All required attributes present → should be valid
        Mockito.when(attrsAll.getValue("name")).thenReturn("myProperty");
        Mockito.when(attrsAll.getValue("class")).thenReturn("java.lang.String");

        // Missing 'name' attribute → should be invalid
        Mockito.when(attrsMissingName.getValue("name")).thenReturn(null);
        Mockito.when(attrsMissingName.getValue("class")).thenReturn("java.lang.String");

        // Missing 'class' attribute → should be invalid
        Mockito.when(attrsMissingClass.getValue("name")).thenReturn("myProperty");
        Mockito.when(attrsMissingClass.getValue("class")).thenReturn(null);

        // Empty 'name' attribute → should be invalid
        Mockito.when(attrsEmptyName.getValue("name")).thenReturn("");
        Mockito.when(attrsEmptyName.getValue("class")).thenReturn("java.lang.String");

        // Empty 'class' attribute → should be invalid
        Mockito.when(attrsEmptyClass.getValue("name")).thenReturn("myProperty");
        Mockito.when(attrsEmptyClass.getValue("class")).thenReturn("");

        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        // Positive case
        assertTrue("validPreconditions should return true when both attributes are present",
                action.callValidPreconditions(ic, "define", attrsAll));

        // Negative cases
        assertFalse("validPreconditions should return false when 'name' attribute is missing",
                action.callValidPreconditions(ic, "define", attrsMissingName));

        assertFalse("validPreconditions should return false when 'class' attribute is missing",
                action.callValidPreconditions(ic, "define", attrsMissingClass));

        assertFalse("validPreconditions should return false when 'name' attribute is empty",
                action.callValidPreconditions(ic, "define", attrsEmptyName));

        assertFalse("validPreconditions should return false when 'class' attribute is empty",
                action.callValidPreconditions(ic, "define", attrsEmptyClass));
    }
}
