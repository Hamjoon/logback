package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PropertyAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Mock the InterpretationContext – PropertyAction does not use it in
        // validPreconditions, but the method signature requires it.
        // -----------------------------------------------------------------
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);

        // -----------------------------------------------------------------
        // 1) Positive case – all required attributes are present.
        // -----------------------------------------------------------------
        AttributesImpl attrsOk = new AttributesImpl();
        attrsOk.addAttribute("", "name", "name", "CDATA", "myProp");
        attrsOk.addAttribute("", "value", "value", "CDATA", "myValue");

        PropertyAction action = new PropertyAction();

        boolean ok = action.validPreconditions(ic, "property", attrsOk);
        assertTrue("validPreconditions should return true when name and value are supplied", ok);

        // -----------------------------------------------------------------
        // 2) Negative case – missing the mandatory 'name' attribute.
        // -----------------------------------------------------------------
        AttributesImpl attrsMissingName = new AttributesImpl();
        attrsMissingName.addAttribute("", "value", "value", "CDATA", "myValue");

        boolean missingName = action.validPreconditions(ic, "property", attrsMissingName);
        assertFalse("validPreconditions should return false when the 'name' attribute is missing", missingName);

        // -----------------------------------------------------------------
        // 3) Negative case – element name is not 'property'.
        // -----------------------------------------------------------------
        boolean wrongElement = action.validPreconditions(ic, "notProperty", attrsOk);
        assertFalse("validPreconditions should return false when the element name is not 'property'", wrongElement);
    }
}
