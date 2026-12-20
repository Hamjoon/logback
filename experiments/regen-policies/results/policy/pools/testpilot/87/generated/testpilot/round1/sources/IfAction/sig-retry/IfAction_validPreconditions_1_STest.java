package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class IfAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Mock the interpretation context – its behaviour is not needed for this test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Instance of the class under test
        IfAction action = new IfAction();

        // -------------------------------------------------
        // 1) Valid pre‑condition: attribute "condition" = "true"
        // -------------------------------------------------
        AttributesImpl attrsTrue = new AttributesImpl();
        attrsTrue.addAttribute("", "condition", "condition", "CDATA", "true");
        assertTrue("validPreconditions should return true when condition=\"true\"",
                action.validPreconditions(ctx, "if", attrsTrue));

        // -------------------------------------------------
        // 2) Valid pre‑condition: attribute "condition" = "false"
        // -------------------------------------------------
        // The IfAction only checks that the attribute exists; it does not evaluate its value.
        AttributesImpl attrsFalse = new AttributesImpl();
        attrsFalse.addAttribute("", "condition", "condition", "CDATA", "false");
        assertTrue("validPreconditions should return true when condition=\"false\" (attribute is present)",
                action.validPreconditions(ctx, "if", attrsFalse));

        // -------------------------------------------------
        // 3) Missing the required "condition" attribute
        // -------------------------------------------------
        AttributesImpl attrsMissing = new AttributesImpl(); // empty attribute list
        assertFalse("validPreconditions should return false when the condition attribute is missing",
                action.validPreconditions(ctx, "if", attrsMissing));
    }
}
