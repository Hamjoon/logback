package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PropertyAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Set up the mock interpretation context hierarchy required by
        // PropertyAction.validPreconditions(...)
        // -----------------------------------------------------------------
        SaxEventInterpretationContext saxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext intCtx = Mockito.mock(InterpretationContext.class);
        Model model = Mockito.mock(Model.class);

        // The action will call: saxCtx.getInterpretationContext()
        // and then: intCtx.getModel()
        Mockito.when(saxCtx.getInterpretationContext()).thenReturn(intCtx);
        Mockito.when(intCtx.getModel()).thenReturn(model);
        // model.add(...) is invoked inside the method – make it a no‑op.
        Mockito.doNothing().when(model).add(Mockito.any());

        // -----------------------------------------------------------------
        // 1) Positive case – all required attributes are present.
        // -----------------------------------------------------------------
        AttributesImpl attrsOk = new AttributesImpl();
        attrsOk.addAttribute("", "name", "name", "CDATA", "myProp");
        attrsOk.addAttribute("", "value", "value", "CDATA", "myValue");

        PropertyAction action = new PropertyAction();

        boolean ok = action.validPreconditions(saxCtx, "property", attrsOk);
        assertTrue("validPreconditions should return true when name and value are supplied", ok);

        // -----------------------------------------------------------------
        // 2) Negative case – missing the mandatory 'name' attribute.
        // -----------------------------------------------------------------
        AttributesImpl attrsMissingName = new AttributesImpl();
        attrsMissingName.addAttribute("", "value", "value", "CDATA", "myValue");

        boolean missingName = action.validPreconditions(saxCtx, "property", attrsMissingName);
        assertFalse("validPreconditions should return false when the 'name' attribute is missing", missingName);

        // -----------------------------------------------------------------
        // 3) Negative case – element name is not 'property'.
        // -----------------------------------------------------------------
        boolean wrongElement = action.validPreconditions(saxCtx, "notProperty", attrsOk);
        assertFalse("validPreconditions should return false when the element name is not 'property'", wrongElement);
    }
}
